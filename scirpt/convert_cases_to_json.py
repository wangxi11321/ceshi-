# coding: utf-8
import json
import click
from pathlib import Path
import logging
from typing import Optional
from tqdm import tqdm

from icd_copilot.utils import (
    configure_logging,
    load_cases_from_path,
    OrderedJSONEncoder,
    init_tokenizer,
)
from icd_copilot.patient_record_to_markdown import case_to_text
from icd_copilot.icd_code_mapper import ICDCodeMapper


def convert_case_to_swift_obj(
    case: dict,
    icd_mapper: ICDCodeMapper,
    include_discharge_diagnosis: bool,
    tokenizer,
    logger,
    include_empty_think: bool = False,
) -> Optional[dict]:
    """将病例转换为 ms-swift 格式的 JSON 对象"""

    system_prompt = """
你是一名专业的病案编码员，熟悉ICD-10，尤其是《疾病分类与代码国家临床版2.0（2022汇总版）》，和编码规则和临床医学知识。
你的任务是根据患者信息的病案记录，判断并以JSON格式输出主诊断和次要诊断的疾病名称和对应的ICD-10编码。次要诊断可以为空列表。
    """
    assistant_content_prefix = "<think>\n\n</think>\n\n" if include_empty_think else ""
    query = "\n\n# 待预测患者信息\n" + case_to_text(
        case,
        header_prefix="##",
        mode="target",
        tokenizer=tokenizer,
        include_discharge_diagnosis=include_discharge_diagnosis,
    )
    query = system_prompt.strip() + query

    if not icd_mapper.validate_and_fix_diagnoses(case["Diagnoses"]):
        logger.error(
            f"⚠️ 诊断（医疗号：{case['MedicalNum']}） {case['Diagnoses']} 存在错误"
        )
        return None

    answer = json.dumps(case["Diagnoses"], ensure_ascii=False, cls=OrderedJSONEncoder)
    messages = []
    messages.append({"role": "user", "content": query})
    messages.append({"role": "assistant", "content": assistant_content_prefix + answer})
    return {"messages": messages}


@click.command()
@click.option(
    "-t",
    "--tokenizer-path",
    type=str,
    default="./models/Qwen3-8B",
    help="Tokenizer路径，用于token长度检查和截断",
)
@click.option(
    "-i",
    "--json-file",
    type=str,
    required=True,
    help="Path to input JSON file or directory containing multiple JSON files",
)
@click.option(
    "-e",
    "--excel-fp",
    default="data/疾病分类与代码国家临床版2.0（2022汇总版）-new.xlsx",
    type=click.Path(exists=True, dir_okay=False),
    help="Excel 文件路径",
)
@click.option(
    "-d",
    "--include-discharge-diagnosis/--no-include-discharge-diagnosis",
    default=False,
    show_default=True,
    help="是否包含出院诊断",
)
@click.option(
    "-o",
    "--output-path",
    required=True,
    type=click.Path(dir_okay=False),
    help="输出 JSON 文件路径",
)
@click.option(
    "-n", "--num-samples", default=-1, type=int, help="导出数量限制，-1表示导出所有"
)
@click.option("-l", "--log-level", default="INFO", show_default=True, help="日志级别")
@click.option(
    "-f",
    "--output-format",
    type=click.Choice(["json", "jsonl"], case_sensitive=False),
    default="json",
    show_default=True,
    help="输出文件格式：json 或 jsonl",
)
@click.option(
    "--max-user-query-len",
    type=int,
    default=15000,
    show_default=True,
    help="限制 user query (messages[0].content) 的最大字符长度",
)
@click.option(
    "--include-empty-think/--no-include-empty-think",
    default=False,
    show_default=True,
    help="是否在 assistant 内容前添加一个空的 <think></think> 前缀",
)
def convert(
    tokenizer_path,
    json_file,
    excel_fp,
    include_discharge_diagnosis,
    output_path,
    num_samples,
    output_format,
    max_user_query_len,
    include_empty_think,
    log_level,
):
    """将病例转换为 ms-swift 格式的 JSON 文件。"""
    configure_logging(level=log_level, use_color=True)
    logger = logging.getLogger("convert_cases_to_json")
    tokenizer = init_tokenizer(tokenizer_path)
    icd_mapper = ICDCodeMapper(excel_fp)

    all_cases = load_cases_from_path(json_file, logger)
    swift_objs = []
    too_long_objs = []
    for idx, case in tqdm(enumerate(all_cases), total=len(all_cases)):
        _obj = convert_case_to_swift_obj(
            case,
            icd_mapper,
            include_discharge_diagnosis,
            tokenizer,
            logger,
            include_empty_think=include_empty_think,
        )
        if _obj is None:
            continue
        user_content = _obj["messages"][0]["content"]
        if len(user_content) > max_user_query_len:
            meta_obj = {
                "messages": _obj["messages"],
                "user_query_len": len(user_content),
            }
            too_long_objs.append(meta_obj)
        else:
            swift_objs.append(_obj)

    # # 随机打乱数据
    # if shuffle:
    #     random.shuffle(swift_objs)
    #     click.echo("已随机打乱数据顺序")

    # 应用数量限制
    if num_samples > 0 and num_samples < len(swift_objs):
        swift_objs = swift_objs[:num_samples]
        click.echo(f"限制导出数量为: {num_samples}")

    # 写入 JSON / JSONL 文件
    # 先创建目录
    Path(output_path).parent.mkdir(parents=True, exist_ok=True)
    with open(output_path, "w", encoding="utf-8") as f:
        if output_format.lower() == "jsonl":
            for obj in swift_objs:
                f.write(json.dumps(obj, ensure_ascii=False))
                f.write("\n")
        else:
            json.dump(swift_objs, f, ensure_ascii=False, indent=2)

    logger.info(
        f"✅ Converted {json_file} -> {output_path} (format={output_format.lower()})"
    )
    logger.info(f"✅ 共处理 {len(swift_objs)} 条数据，超长 {len(too_long_objs)} 条")

    # 如果有超长 user query，额外输出到一个检查用文件
    if too_long_objs:
        too_long_path = str(Path(output_path).with_suffix("")) + "_too_long.json"
        Path(too_long_path).parent.mkdir(parents=True, exist_ok=True)
        with open(too_long_path, "w", encoding="utf-8") as f:
            json.dump(too_long_objs, f, ensure_ascii=False, indent=2)
        logger.info(f"✅ 超长 user query 另存为: {too_long_path}")


if __name__ == "__main__":
    convert()

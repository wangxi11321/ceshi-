#!/usr/bin/env python3
# -*- coding: utf-8 -*-
from collections import OrderedDict
import json
import logging
from typing import Dict, Any, List, Optional, Tuple, Literal

from .utils import (
    dict_to_markdown,
    truncate_text_by_tokens,
    ResultOrderedJSONEncoder,
    init_tokenizer,
)

class PatientRecordToMarkdown:
    """
    将病人结构化的病历数据转换为Markdown字符串
    """

    def __init__(self, tokenizer):
        # 字段映射
        self.field_mapping = {
            "PatId": "患者ID",
            "Blh": "病历号",
            "MedicalNum": "医疗号",
            "Xsnl": "年龄",
            "Sex": "性别",
            "Ryrq": "入院时间",
            "OutHospTime": "出院时间",
            "Ryksmc": "入院科室",
            "Cyksmc": "出院科室",
            "Diagnoses.Main": "主要诊断",
            "Diagnoses.Others": "其他诊断",
            "Diagnoses.Pathologys": "病理诊断",
            "Procedures": "手术操作",
            "InHospRecord": "入院记录",
            "OutHospRecord": "出院记录",
            "OperationRecords": "手术记录",
            "TempMedicalOrders": "临时医嘱",
            "RisResults": "检查结果",
            "PathoogyResult": "病理结果"
        }
        self._tokenizer = tokenizer

    def _truncate_text(self, text: str, max_tokens: int, sep: str="\n") -> str:
        return truncate_text_by_tokens(
            text, self._tokenizer, max_tokens, sep=sep, truncation_strategy="right"
        )

    def get_discharge_diagnoses(self, patient: dict) -> str:
        # 获取医生写的出院诊断，如 “1.鲍曼不动杆菌性肺炎\r\n2.脓毒性休克\r\n3.呼吸衰竭\r\n4.急性肾功能不全\r\n5.慢性心功能不全急性加重”
        cand_keys = ["出院诊断", "出院诊断：", "出院诊断:"]
        if "OutHospRecord" in patient:
            for key in cand_keys:
                if key in patient["OutHospRecord"]:
                    return patient["OutHospRecord"][key]
        return ""

    @classmethod
    def _clean_key_name(cls, data: dict) -> dict:
        # 递归清理键名，移除多余空格，以及字符串前后的中英文冒号
        if isinstance(data, dict):
            new_data = {}
            for key, value in data.items():
                # 清理键名
                clean_key = key.strip().strip('：').strip(':')
                # 递归处理值
                new_data[clean_key] = cls._clean_key_name(value)
            return new_data
        elif isinstance(data, list):
            return [cls._clean_key_name(item) for item in data]
        else:
            return data

    def _convert_diagnoses(self, patient: dict, header_prefix: str = "###") -> list:
        content = []
        # 添加诊断信息
        if "Diagnoses" in patient:
            diagnoses = patient["Diagnoses"]

            # 主要诊断
            if "Main" in diagnoses and diagnoses["Main"]:
                content.append(f"{header_prefix} 主要诊断")
                content.append("")
                main_diagnosis = diagnoses["Main"]
                content.append(f"- 诊断名称: {main_diagnosis.get('Name', '')}")
                content.append(f"- 诊断代码: {main_diagnosis.get('Code', '')}")
                content.append("")

            # 其他诊断
            if "Others" in diagnoses and diagnoses["Others"]:
                content.append(f"{header_prefix} 其他诊断")
                content.append("")
                content.append("| 序号 | 诊断名称 | 诊断代码 |")
                content.append("|------|----------|----------|")

                for j, diagnosis in enumerate(diagnoses["Others"], 1):
                    name = diagnosis.get('Name', '')
                    code = diagnosis.get('Code', '')
                    content.append(f"| {j} | {name} | {code} |")

                content.append("")

            # 病理诊断
            if "Pathologys" in diagnoses and diagnoses["Pathologys"]:
                content.append(f"{header_prefix} 病理诊断")
                content.append("")
                for pathology in diagnoses["Pathologys"]:
                    content.append(f"- {pathology}")
                content.append("")

        return content

    def _convert_basic_info(self, patient: dict, header_prefix: str = "###") -> list:
        content = []
        # 添加基本信息（合并为一块，不包含患者ID和医疗号）
        content.append(f"{header_prefix} 基本信息")
        content.append("")

        # 构建基本信息段落
        basic_info_parts = []

        # 添加基本信息字段（排除患者ID和医疗号）
        basic_fields = ["Xsnl", "Sex", "Ryrq", "OutHospTime", "Ryksmc", "Cyksmc"]
        for field in basic_fields:
            if field in patient:
                field_name = self.field_mapping.get(field, field)
                field_value = patient[field]
                basic_info_parts.append(f"{field_name}：{field_value}")

        # 将所有基本信息合并为一个段落
        if basic_info_parts:
            content.append("；".join(basic_info_parts) + "。")
            content.append("")

        return content

    def _convert_procedures(self, patient: dict, header_prefix: str = "###") -> list:
        content = []
        # 添加手术操作
        if "Procedures" in patient and patient["Procedures"]:
            content.append(f"{header_prefix} 手术操作")
            content.append("")
            content.append("| 序号 | 操作名称 | 操作代码 | 日期 | 级别 |")
            content.append("|------|----------|----------|------|------|")

            for j, procedure in enumerate(patient["Procedures"], 1):
                name = procedure.get('Name', '')
                code = procedure.get('Code', '')
                date = procedure.get('Date', '')
                level = procedure.get('Level', '')
                content.append(f"| {j} | {name} | {code} | {date} | {level} |")

            content.append("")

        return content

    def _convert_in_hosp_record(self, patient: dict, header_prefix: str = "###") -> list:
        content = []
        # 添加入院记录（key和value拼接）
        if "InHospRecord" in patient and patient["InHospRecord"]:
            content.append(f"{header_prefix} 入院记录")
            content.append("")

            in_hosp_record = patient["InHospRecord"]
            in_hosp_content = []
            seen_keys = set()  # 用于跟踪已处理的键名

            # 将所有入院记录内容的key和value拼接在一起
            for key, value in in_hosp_record.items():
                if value:  # 只显示非空值
                    # 清理键名，移除多余空格
                    clean_key = key.strip()

                    # 检查键名是否以冒号结尾，避免重复添加
                    if clean_key.endswith('：'):
                        key_with_colon = clean_key
                    else:
                        key_with_colon = f"{clean_key}："

                    # 处理长文本，确保换行正确
                    if isinstance(value, str):
                        # 将\r\n转换为\n，然后分割为段落
                        paragraphs = value.replace('\r\n', '\n').split('\n')
                        for i, paragraph in enumerate(paragraphs):
                            if paragraph.strip():  # 只添加非空段落
                                # 对于重复的键名，只在第一次添加键名
                                if clean_key in seen_keys or i > 0:
                                    in_hosp_content.append(paragraph.strip())
                                else:
                                    in_hosp_content.append(f"{key_with_colon}{paragraph.strip()}")
                                    seen_keys.add(clean_key)
                    else:
                        # 对于重复的键名，只在第一次添加键名
                        if clean_key in seen_keys:
                            in_hosp_content.append(str(value))
                        else:
                            in_hosp_content.append(f"{key_with_colon}{str(value)}")
                            seen_keys.add(clean_key)

            # 将所有内容合并为一个段落
            if in_hosp_content:
                content.append("\n".join(in_hosp_content))
                content.append("")

        return content

    def _convert_out_hosp_record(
        self,
        patient: dict,
        header_prefix: str = "###",
        include_discharge_diagnosis: bool = False,
    ) -> list:
        # 一些需要放到最末尾的keys
        keys_to_move_end = ["辅助检查"]

        content = []
        # 添加出院记录（key和value拼接）
        if "OutHospRecord" in patient and patient["OutHospRecord"]:
            content.append(f"{header_prefix} 出院记录")
            content.append("")

            out_hosp_record = patient["OutHospRecord"]
            out_hosp_record = self._clean_key_name(out_hosp_record)

            if "入院日期" in out_hosp_record:
                content.append(f"- 入院日期：{out_hosp_record.pop('入院日期')}")
            if "出院日期" in out_hosp_record:
                content.append(f"- 出院日期：{out_hosp_record.pop('出院日期')}")
            if content[-1] != "":
                content.append("")

            if not include_discharge_diagnosis:
                # 移除出院诊断相关字段
                out_hosp_record.pop("出院诊断", None)

            # 把要放到末尾的key移到一个新的有序字典
            reordered_dict = OrderedDict()
            for key, value in out_hosp_record.items():
                if key not in keys_to_move_end:
                    reordered_dict[key] = value

            out_hosp_content = []

            # 将所有出院记录内容的key和value拼接在一起
            for key, value in reordered_dict.items():
                value = value.strip().replace('\r\n', '\n')
                if value:  # 只显示非空值
                    out_hosp_content.append(
                        dict_to_markdown(
                            {key: value}, header_prefix=header_prefix + "#"
                        ) + "\n"
                    )
            for key in keys_to_move_end:
                if key in out_hosp_record:
                    value = out_hosp_record[key].strip().replace('\r\n', '\n')
                    if value:  # 只显示非空值
                        _val = dict_to_markdown(
                            {key: value}, header_prefix=header_prefix + "#"
                        )
                        out_hosp_content.append(self._truncate_text(_val, max_tokens=1000) + "\n")

            # 将所有内容合并为一个段落
            if out_hosp_content:
                content.append("\n".join(out_hosp_content).strip())
                content.append("")

        return content

    def _convert_operation_records(self, patient: dict, header_prefix: str = "###") -> list:
        content = []
        # 添加手术记录（key和value拼接）
        if "OperationRecords" in patient and patient["OperationRecords"]:
            content.append(f"{header_prefix} 手术记录")
            content.append("")
            operation_records = patient["OperationRecords"]
            operation_content = []

            if isinstance(operation_records, dict):
                for key, value in operation_records.items():
                    if value:
                        value = str(value).replace('\r\n', '\n')
                        # 检查键名是否以冒号结尾，避免重复添加
                        if key.endswith('：'):
                            operation_content.append(f"{key}{value}")
                        else:
                            operation_content.append(f"{key}：{value}")
            elif isinstance(operation_records, list):
                for record in operation_records:
                    if record:
                        operation_content.append(str(record).replace('\r\n', '\n'))

            if operation_content:
                content.append("\n".join(operation_content))
                content.append("")

        return content

    def _convert_temp_medical_orders(self, patient: dict, header_prefix: str = "###") -> list:
        content = []
        # 添加临时医嘱
        if "TempMedicalOrders" in patient and patient["TempMedicalOrders"]:
            content.append(f"{header_prefix} 临时医嘱")
            content.append("")
            temp_orders = patient["TempMedicalOrders"]
            if isinstance(temp_orders, list):
                for order in temp_orders:
                    content.append(f"- {json.dumps(order, ensure_ascii=False, indent=2)}")
            else:
                content.append(json.dumps(temp_orders, ensure_ascii=False, indent=2))
            content.append("")

        return content

    def _convert_ris_results(self, patient: dict, header_prefix: str = "###") -> list:
        content = []
        # 添加检查结果（合并为一块）
        if "RisResults" in patient and patient["RisResults"]:
            content.append(f"{header_prefix} 检查结果")
            content.append("")

            results_content = []
            for result in patient["RisResults"]:
                if "ItemName" in result and "ItemResult" in result:
                    name = result['ItemName']
                    item_result = result['ItemResult'].strip().replace('\r\n', '\n')
                    results_content.append(f"- {name}：{item_result}")

            if results_content:
                _content = self._truncate_text("\n".join(results_content), max_tokens=1000)
                content.append(_content)
                content.append("")

        return content

    def _convert_pathology_result(self, patient: dict, header_prefix: str = "###") -> list:
        content = []
        # 添加病理结果（合并为一块）
        if "PathoogyResult" in patient and patient["PathoogyResult"]:
            content.append(f"{header_prefix} 病理结果")
            content.append("")

            results_content = []
            for result in patient["PathoogyResult"]:
                if "ItemName" in result and "ItemResult" in result:
                    name = result['ItemName']
                    item_result = result['ItemResult'].strip().replace('\r\n', '\n')
                    results_content.append(f"- {name}：{item_result}")

            if results_content:
                _content = self._truncate_text("\n".join(results_content), max_tokens=1000)
                content.append(_content)
                content.append("")

        return content

    def convert_to_markdown(
        self,
        patient: dict,
        header_prefix: str = "###",
        mode: Literal["example", "target"] = "example",
        include_discharge_diagnosis: bool = False,
    ) -> str:
        """
        将单个患者的结构化数据转换为Markdown字符串

        Args:
            patient: 患者数据字典
            header_prefix: Markdown标题前缀
            mode: 转换模式，"example"表示完整示例，包含疾病诊断信息；"target"表示待预测的输入信息，不包含疾病诊断信息
            include_discharge_diagnosis: 是否包含出院诊断

        Returns:
            Markdown格式的字符串
        """
        # 开始构建Markdown内容
        markdown_content = []

        # 获取医生写的出院诊断
        discharge_diagnosis_text = self.get_discharge_diagnoses(patient)

        # 规整患者数据键名
        patient = self._clean_key_name(patient)

        # 添加基本信息
        markdown_content.extend(self._convert_basic_info(patient, header_prefix))

        # 添加入院记录
        markdown_content.extend(self._convert_in_hosp_record(patient, header_prefix))

        # 添加出院记录
        markdown_content.extend(self._convert_out_hosp_record(patient, header_prefix, include_discharge_diagnosis=False))

        # 添加病理结果
        markdown_content.extend(self._convert_pathology_result(patient, header_prefix))

        # 添加临时医嘱
        markdown_content.extend(self._convert_temp_medical_orders(patient, header_prefix))

        # 添加检查结果
        markdown_content.extend(self._convert_ris_results(patient, header_prefix))

        # 添加手术操作
        markdown_content.extend(self._convert_procedures(patient, header_prefix))

        # 添加手术记录
        markdown_content.extend(self._convert_operation_records(patient, header_prefix))

        if include_discharge_diagnosis and discharge_diagnosis_text:
            # 添加出院诊断
            markdown_content.append(f"{header_prefix} 临床医生填写的出院诊断")
            markdown_content.append("")
            markdown_content.append(discharge_diagnosis_text)
            markdown_content.append("")

        if mode == "example":
            # 添加诊断信息
            markdown_content.extend(self._convert_diagnoses(patient, header_prefix))

        # 返回Markdown字符串
        return '\n'.join(markdown_content).strip().replace('\r\n', '\n')


def filter_reports(reports: List[Dict[str, Any]]) -> List[Dict[str, Any]]:
    """过滤检验报告中的非异常情况"""
    filtered_reports = []
    for report in reports:
        if "未见异常" in str(report):
            continue
        if isinstance(report, str):
            filtered_reports.append(report)
            continue
        if report.get("检验定性结果名称", "").strip() != "异常":
            continue
        report_str = ""
        _unit = report.pop("检验定量结果计量单位", "")
        if "检验定量结果" in report:
            report["检验定量结果"] = f"{report['检验定量结果']} {_unit}"
        for key, value in report.items():
            report_str += f"- {key}: {value}\n"
        if report_str:
            report_str = report_str[2:]  # 去掉开头的 "- "
        filtered_reports.append(report_str)
    return filtered_reports


DEFAULT_TOKENIZER = init_tokenizer("./models/Qwen3-8B")

def case_to_text(
    example: Dict[str, Any],
    header_prefix: str = "###",
    mode: Literal["example", "target"] = "example",
    include_discharge_diagnosis: bool = False,
    tokenizer=DEFAULT_TOKENIZER
) -> str:
    """ 将病例转换为Markdown格式的文本
    Args:
        example: Dict[str, Any]
        header_prefix: str
        mode: str = "example"
            - "example": 完整示例，包含疾病诊断信息
            - "target": 待预测的输入信息，不包含疾病诊断信息
        include_discharge_diagnosis: bool = False
            - True: 包含出院诊断
            - False: 不包含出院诊断
    Returns:
        str
    """
    converter = PatientRecordToMarkdown(tokenizer)
    markdown_text = converter.convert_to_markdown(
        example,
        header_prefix=header_prefix,
        mode=mode,
        include_discharge_diagnosis=include_discharge_diagnosis,
    )
    return markdown_text

def case_to_messages_v2(
    case: dict,
    *,
    include_discharge_diagnosis: bool,
    include_empty_think: bool,
) -> List[Dict[str, Any]]:
    """将病例转换为 ms-swift 格式的 messages 列表"""
    system_prompt = """
你是一名专业的病案编码员，熟悉ICD-10，尤其是《疾病分类与代码国家临床版2.0（2022汇总版）》，你熟悉编码规则和临床医学知识。
你的任务是根据患者的病案信息，回答用户的问题。
    """
    messages = []
    messages.append({"role": "system", "content": system_prompt.strip()})
    assistant_content_prefix = "<think>\n\n</think>\n\n" if include_empty_think else ""
    query = "\n\n# 待预测患者信息\n" + case_to_text(
        case,
        header_prefix="##",
        mode="target",
        include_discharge_diagnosis=include_discharge_diagnosis,
    )
    # query = system_prompt.strip() + query
    messages.append({"role": "user", "content": query.strip()})
    main_query = "预测主诊断的疾病名称和对应的ICD-10编码，并以JSON格式输出。"
    main_answer = json.dumps(
        case["病案编码"]["diagnoses"]["main"],
        ensure_ascii=False,
        cls=ResultOrderedJSONEncoder,
    )
    messages.append({"role": "user", "content": main_query})
    messages.append(
        {"role": "assistant", "content": assistant_content_prefix + main_answer}
    )
    others_query = "预测次要诊断的疾病名称和对应的ICD-10编码，并以JSON列表格式输出。若不存在则返回空列表。"
    others_answer = json.dumps(
        case["病案编码"]["diagnoses"]["others"],
        ensure_ascii=False,
        cls=ResultOrderedJSONEncoder,
    )
    messages.append({"role": "user", "content": others_query})
    messages.append(
        {"role": "assistant", "content": assistant_content_prefix + others_answer}
    )
    # breakpoint()

    return messages


def case_to_messages_v3(
    case: dict,
    *,
    main_think: str,
    include_discharge_diagnosis: bool,
    tokenizer=None,
    max_tokens: Optional[int] = None,
) -> Tuple[List[Dict[str, Any]], str]:
    """将病例转换为 ms-swift 格式的 messages 列表"""
    logger = logging.getLogger(__name__)
    
    system_prompt = """
你是一名专业的病案编码员，熟悉ICD-10，尤其是《疾病分类与代码国家临床版2.0（2022汇总版）》，你熟悉编码规则和临床医学知识。
你的任务是根据患者的病案信息，回答用户的问题。
    """
    if tokenizer is not None:
        assert (
            max_tokens is not None
        ), "max_tokens is required when tokenizer is provided"
    messages = []
    messages.append({"role": "system", "content": system_prompt.strip()})
    main_think = main_think.strip() if main_think else ""
    assistant_content_prefix = f"<think>\n{main_think}\n</think>\n\n"
    query = "\n\n# 待预测患者信息\n" + case_to_text(
        case,
        header_prefix="##",
        mode="target",
        include_discharge_diagnosis=include_discharge_diagnosis,
    )
    query = query.strip()
    messages.append({"role": "user", "content": query})
    main_query = "预测主诊断的疾病名称和对应的ICD-10编码，并以JSON格式输出。"
    main_answer = json.dumps(
        case["病案编码"]["diagnoses"]["main"],
        ensure_ascii=False,
        cls=ResultOrderedJSONEncoder,
    )
    solution = main_answer
    main_answer = assistant_content_prefix + main_answer

    messages.append({"role": "user", "content": main_query})
    messages.append({"role": "assistant", "content": main_answer})

    if tokenizer is not None and max_tokens is not None:
        remaining_tokens = max_tokens
        for idx, msg in enumerate(messages):
            if idx == 1:
                continue
            remaining_tokens -= len(tokenizer.encode(msg["content"]))
        if remaining_tokens <= 500:
            logger.warning("👹 主诊断剩余患者信息的长度过低: %d", remaining_tokens)
            return [], ""
        if remaining_tokens <= 2000:
            logger.warning("⚠️ 主诊断剩余患者信息的长度过低: %d", remaining_tokens)
        query = truncate_text_by_tokens(
            query, tokenizer, remaining_tokens, sep="\n", truncation_strategy="right"
        )
        messages[1]["content"] = query

    return messages, solution

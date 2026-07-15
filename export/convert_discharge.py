#!/usr/bin/env python3
"""
出院诊断智能生成 - 数据转换脚本（基于真实病历样例）
输入：超级病历JSON文件
输出：ms-swift格式训练样本（JSONL）
"""

import json
import re
import random
from datetime import datetime
from typing import List, Dict, Any, Tuple, Optional

# ------------------------- 时间解析工具 -------------------------
def parse_datetime(time_str: Any) -> datetime:
    """解析各种时间格式，返回datetime对象，无法解析则返回datetime.max"""
    if not time_str:
        return datetime.max
    if isinstance(time_str, datetime):
        return time_str
    time_str = str(time_str).strip()
    # 常见格式
    formats = [
        "%Y-%m-%d %H:%M:%S.%f",
        "%Y-%m-%d %H:%M:%S",
        "%Y%m%d%H:%M:%S",
        "%Y%m%d%H:%M",
        "%Y%m%d",
        "%Y-%m-%d",
    ]
    for fmt in formats:
        try:
            if "H" not in fmt:
                return datetime.strptime(time_str[:10], fmt)
            return datetime.strptime(time_str[:19], fmt)
        except:
            continue
    # 从文本中提取
    match = re.search(r'(\d{4}[-/]\d{1,2}[-/]\d{1,2}\s+\d{1,2}:\d{2})', time_str)
    if match:
        return datetime.strptime(match.group(1), "%Y-%m-%d %H:%M")
    return datetime.max

def calc_hospital_days(ryrq: str, out_time: str) -> int:
    """计算住院天数"""
    try:
        d1 = parse_datetime(ryrq)
        d2 = parse_datetime(out_time)
        if d1 != datetime.max and d2 != datetime.max:
            return (d2 - d1).days + 1
    except:
        pass
    return 0

# ------------------------- 字段提取函数 -------------------------
def extract_patient_info(record: Dict) -> Dict:
    ryrq = record.get("Ryrq", "")
    out_time = record.get("OutHospTime", "")
    days = calc_hospital_days(ryrq, out_time)
    return {
        "sex": record.get("Sex", "").strip(),
        "age": record.get("Xsnl", "").strip(),
        "admit_dept": record.get("Ryksmc", "").strip(),
        "discharge_dept": record.get("Cyksmc", "").strip(),
        "days": days
    }

def extract_in_hosp_record(record: Dict) -> Dict:
    """提取入院记录关键段落"""
    inhosp = record.get("InHospRecord")
    if not inhosp:
        inhosp = {}
    chief = ""
    present = ""
    past = []
    physical_abnormal = []
    specialist = ""
    auxiliary = ""
    
    for k, v in inhosp.items():
        if not v:
            continue
        s = str(v).strip()
        if "主  诉" in k or "主诉" in k:
            chief = s[:200]
        elif "现病史" in k:
            present = s[:600]
        elif "疾病史" in k or "手术史" in k or "过去发病史" in k or "传染病史" in k or "过敏史" in k or "过去孕产史" in k or "输血史" in k:
            if s and len(s) > 5 and not s.startswith("否认"):
                past.append(s)
        elif any(w in k for w in ["一般情况", "胸部", "腹部", "四肢", "皮肤", "神经系统"]) and any(ab in s for ab in ["异常", "压痛", "肿胀", "阳性", "减退", "亢进"]):
            physical_abnormal.append(s[:100])
        elif "专　科　情　况" in k:
            specialist = s[:200]
        elif "辅助检查" in k:
            auxiliary = s[:300]
    
    past_text = "；".join(past)[:400] if past else "无特殊"
    abnormal_text = "；".join(physical_abnormal)[:300] if physical_abnormal else "无阳性发现"
    
    return {
        "chief_complaint": chief or "无",
        "present_illness": present or "无",
        "past_history": past_text,
        "physical_abnormal": abnormal_text,
        "specialist": specialist or "无",
        "auxiliary": auxiliary or "无"
    }

def extract_out_hosp_record(record: Dict) -> Dict:
    """提取出院记录，排除诊断段落"""
    out = record.get("OutHospRecord")
    if not out:
        out = {}
    summary = ""
    treatment = ""
    discharge_status = ""
    admission_diagnosis = ""
    discharge_advice = ""
    
    for k, v in out.items():
        if "住院简要病史" in k and "诊断" not in k:
            summary = str(v)[:500]
        elif "诊疗经过" in k and "_" not in k:
            treatment = str(v)[:800]
        elif "出院情况" in k and "_" not in k:
            discharge_status = str(v)[:400]
        elif "入院诊断" in k:
            admission_diagnosis = str(v)[:400]
        elif "出院医嘱" in k:
            discharge_advice = str(v)[:400]
    
    return {
        "summary": summary or "无",
        "treatment": treatment or "无",
        "discharge_status": discharge_status or "无",
        "admission_diagnosis": admission_diagnosis or "无",
        "discharge_advice": discharge_advice or "无"
    }

def collect_timeline_events(record: Dict) -> List[Tuple[datetime, str, str]]:
    """收集所有带时间的事件，返回 (时间, 类型, 内容)"""
    events = []
    
    # 1. 检验异常结果
    exam_results = record.get("ExamResults", {})
    if exam_results:
        exam_results_list = exam_results.get("examResults", [])
        if exam_results_list:
            for proj in exam_results_list:
                dt = parse_datetime(proj.get("approveDate", ""))
                project_name = proj.get("projectName", "")  # 检验项目名称
                abnormal_items = []
                for item in proj.get("examItems", []):
                    res = str(item.get("examResult", ""))
                    ref = str(item.get("referPrint", ""))
                    unit = str(item.get("itemUnit", ""))
                    item_name = item.get('itemCName','')
                    # 判断异常：有箭头、有危、或数值明显超范围
                    is_abnormal = False
                    # 1. 直接标记异常
                    if any(s in res for s in ["↑", "↓", "*", "危", "H", "L"]):
                        is_abnormal = True
                    # 2. 有参考范围且为数值型结果，比较是否超出范围
                    elif ref and ref.strip():
                        # 提取数值部分（去除单位）
                        num_match = re.match(r'([\d.]+)', res)
                        if num_match:
                            try:
                                val = float(num_match.group(1))
                                # 解析参考范围 "40 - 75" 格式
                                ref_match = re.search(r'([\d.]+)\s*[-~～]\s*([\d.]+)', ref)
                                if ref_match:
                                    ref_min = float(ref_match.group(1))
                                    ref_max = float(ref_match.group(2))
                                    if val < ref_min or val > ref_max:
                                        is_abnormal = True
                            except:
                                pass
                    if is_abnormal:
                        # 清理单位：去除结果中已有的单位部分，避免重复，但保留异常标记
                        res_clean = res.strip()
                        # 提取异常标记（如果有）
                        mark = ""
                        for m in ["↑", "↓", "*", "危", "H", "L"]:
                            if m in res_clean:
                                mark = m
                                break
                        # 清理单位：如果结果中已经包含单位，则不再添加
                        if unit:
                            # 检查结果是否已经包含单位
                            if res_clean.endswith(unit):
                                abnormal_items.append(f"{item_name} {res_clean}")
                            else:
                                # 保留异常标记
                                abnormal_items.append(f"{item_name} {res_clean}{unit}")
                        else:
                            abnormal_items.append(f"{item_name} {res_clean}")
                if abnormal_items:
                    # 添加检验项目名称
                    if project_name:
                        content = f"【检验异常】{dt.strftime('%Y-%m-%d %H:%M')} [{project_name}] " + "；".join(abnormal_items[:8])
                    else:
                        content = f"【检验异常】{dt.strftime('%Y-%m-%d %H:%M')} " + "；".join(abnormal_items[:8])
                    events.append((dt, "lab", content))
    
    # 2. 影像报告
    ris = record.get("RisResults", [])
    if ris:
        for r in ris:
            dt = parse_datetime(r.get("reportTime", ""))
            exam = r.get("itemName", "")  # 检查项
            body_part = r.get("bodyPart", "") or r.get("检查部位", "")  # 检查部位
            result = r.get("itemResult", "")  # 检查结果
            findings = r.get("checkView", "") or r.get("检查所见", "")  # 检查所见
            
            # 构建内容
            if exam and result:
                content = f"【影像报告】{dt.strftime('%Y-%m-%d %H:%M')} {exam}：{result[:100]}"
                events.append((dt, "imaging", content))
            elif exam and findings:
                content = f"【影像报告】{dt.strftime('%Y-%m-%d %H:%M')} {exam}：{findings[:150]}"
                events.append((dt, "imaging", content))
    
    # 3. 病理结果
    path = record.get("PathologyResult", [])
    if path:
        for p in path:
            dt = parse_datetime(p.get("reportTime", ""))
            item_name = p.get("itemName", "")
            result = p.get("itemResult", "")
            if result:
                if item_name:
                    content = f"【病理结果】{dt.strftime('%Y-%m-%d %H:%M')} {item_name}：{result[:200]}"
                else:
                    content = f"【病理结果】{dt.strftime('%Y-%m-%d %H:%M')} {result[:200]}"
                events.append((dt, "pathology", content))
    
    # 4. 手术/操作（多个来源）
    # Procedures - 直接展示
    procedures = record.get("Procedures", [])
    if procedures:
        for p in procedures:
            dt = parse_datetime(p.get("date", ""))
            name = p.get("name", "")
            memo = p.get("memo", "")
            level = p.get("level", "")
            if name:
                content_parts = [f"【手术或操作】{dt.strftime('%Y-%m-%d %H:%M')}"]
                if memo:
                    content_parts.append(memo)
                content_parts.append(name)
                if level:
                    content_parts.append(f"{level}")
                content = " ".join(content_parts)
                events.append((dt, "procedure", content))
    # UncategorizedSurgeries - 手术操作
    uncategorized = record.get("UncategorizedSurgeries", [])
    if uncategorized:
        for u in uncategorized:
            dt = parse_datetime(u.get("djrq", ""))
            name = u.get("ssmc", "")
            memo = u.get("memo", "")
            djmc = u.get("djmc", "")
            mzmc = u.get("mzmc", "")
            if name:
                content_parts = [f"【手术或操作】{dt.strftime('%Y-%m-%d %H:%M')}"]
                if memo:
                    content_parts.append(memo)
                content_parts.append(name)
                if djmc:
                    content_parts.append(f"{djmc}")
                if mzmc:
                    content_parts.append(f"（{mzmc}）")
                content = " ".join(content_parts)
                events.append((dt, "surgery", content))
    # OperationRecords
    op_rec = record.get("OperationRecords")
    if op_rec:
        # 提取手术日期和手术名称、术后诊断
        surgery_date = ""
        surgery_name = ""
        post_op_diagnosis = ""
        for k, v in op_rec.items():
            if "手术日期" in k and v:
                surgery_date = str(v)
            elif "手术名称" in k and v:
                surgery_name = str(v)
            elif "术后诊断" in k and v:
                post_op_diagnosis = str(v)
        if surgery_name:
            dt = parse_datetime(surgery_date) if surgery_date else datetime.max
            content_parts = [f"【手术记录】{dt.strftime('%Y-%m-%d %H:%M')}"]
            content_parts.append(f"名称：{surgery_name}")
            if post_op_diagnosis:
                content_parts.append(f"，术后诊断：{post_op_diagnosis}")
            content = " ".join(content_parts)
            events.append((dt, "surgery_record", content))
    
    # 5. 危急值记录
    critical = record.get("CriticalValueRecord")
    if critical:
        for k, v in critical.items():
            if v:
                text = str(v)
                dt_match = re.search(r'(\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2})', text)
                dt = parse_datetime(dt_match.group(1)) if dt_match else datetime.max
                content = f"【危急值】{dt.strftime('%Y-%m-%d %H:%M')} {text[:150]}"
                events.append((dt, "critical", content))
    
    # 6. 主任查房记录
    chief_ward_round = record.get("ChiefWardRoundRecord")
    if chief_ward_round:
        text = chief_ward_round.get("文档内容", "")
        dt_match = re.search(r'(\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2})', text)
        dt = parse_datetime(dt_match.group(1)) if dt_match else datetime.max
        # 提取含"诊断"、"手术"、"指示"的关键句
        key_sentences = []
        sentences = re.split(r'[。！？；]', text)
        for sentence in sentences:
            if any(keyword in sentence for keyword in ["诊断", "手术", "指示"]):
                key_sentences.append(sentence.strip())
        if key_sentences:
            content = f"【主任查房】{dt.strftime('%Y-%m-%d %H:%M')} " + "；".join(key_sentences[:3])
        else:
            content = f"【主任查房】{dt.strftime('%Y-%m-%d %H:%M')} {text[:200]}"
        events.append((dt, "ward_round", content))
    
    # 7. 副主任查房记录
    associate_ward_round = record.get("AssociateChiefWardRoundRecord")
    if associate_ward_round:
        text = associate_ward_round.get("文档内容", "")
        dt_match = re.search(r'(\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2})', text)
        dt = parse_datetime(dt_match.group(1)) if dt_match else datetime.max
        # 提取含"诊断"、"手术"、"指示"的关键句
        key_sentences = []
        sentences = re.split(r'[。！？；]', text)
        for sentence in sentences:
            if any(keyword in sentence for keyword in ["诊断", "手术", "指示"]):
                key_sentences.append(sentence.strip())
        if key_sentences:
            content = f"【副主任查房】{dt.strftime('%Y-%m-%d %H:%M')} " + "；".join(key_sentences[:3])
        else:
            content = f"【副主任查房】{dt.strftime('%Y-%m-%d %H:%M')} {text[:200]}"
        events.append((dt, "ward_round", content))
    
    # 8. 转入记录
    transfer_in = record.get("TransferInRecord")
    if transfer_in:
        for k, v in transfer_in.items():
            if v:
                text = str(v)
                dt_match = re.search(r'(\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2})', text)
                dt = parse_datetime(dt_match.group(1)) if dt_match else datetime.max
                content = f"【转入记录】{dt.strftime('%Y-%m-%d %H:%M')} {text[:200]}"
                events.append((dt, "transfer", content))
    
    # 9. 转出记录
    transfer_out = record.get("TransferOutRecord")
    if transfer_out:
        for k, v in transfer_out.items():
            if v:
                text = str(v)
                dt_match = re.search(r'(\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2})', text)
                dt = parse_datetime(dt_match.group(1)) if dt_match else datetime.max
                content = f"【转出记录】{dt.strftime('%Y-%m-%d %H:%M')} {text[:200]}"
                events.append((dt, "transfer", content))
    
    # 10. 有创操作记录
    invasive = record.get("InvasiveProcedureRecord")
    if invasive:
        for k, v in invasive.items():
            if v:
                text = str(v)
                dt_match = re.search(r'(\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2})', text)
                dt = parse_datetime(dt_match.group(1)) if dt_match else datetime.max
                content = f"【有创操作】{dt.strftime('%Y-%m-%d %H:%M')} {text[:200]}"
                events.append((dt, "invasive", content))
    
    # 11. 其他记录类型
    other_records = [
        ("DaySurgery24hRecord", "日间手术"),
        ("DeathWithin24hRecord", "24小时内死亡"),
        ("RescueRecord", "抢救记录"),
        ("BloodTransfusionRecord", "输血记录")
    ]
    for record_name, record_type in other_records:
        other_record = record.get(record_name)
        if other_record:
            for k, v in other_record.items():
                if v:
                    text = str(v)
                    dt_match = re.search(r'(\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2})', text)
                    dt = parse_datetime(dt_match.group(1)) if dt_match else datetime.max
                    content = f"【{record_type}】{dt.strftime('%Y-%m-%d %H:%M')} {text[:200]}"
                    events.append((dt, "other", content))
    
    # 12. 临时医嘱（全部医嘱）
    tmp_orders = record.get("TempMedicalOrders", [])
    if tmp_orders:
        for o in tmp_orders:
            content = o.get("operationOrderContent", "")
            if content:
                dt = parse_datetime(o.get("operationOrderTime", ""))
                # 只存储原始内容，时间在合并时统一添加
                events.append((dt, "order", content))
    
    # 按时间排序
    events.sort(key=lambda x: x[0])
    
    # 处理医嘱：同一时间的医嘱内容拼接
    order_events = []
    other_events = []
    for dt, typ, cont in events:
        if typ == "order":
            order_events.append((dt, cont))
        else:
            other_events.append((dt, typ, cont))
    
    # 合并相同时间的医嘱
    merged_orders = []
    current_dt = None
    current_orders = []
    for dt, cont in order_events:
        if dt == current_dt:
            # 直接添加原始内容，不包含时间
            current_orders.append(cont.strip())
        else:
            if current_orders:
                # 拼接当前时间的所有医嘱，只添加一次时间
                merged_content = f"【医嘱】{current_dt.strftime('%Y-%m-%d %H:%M')} " + "；".join(current_orders)
                merged_orders.append((current_dt, "order", merged_content))
            # 开始处理新时间的医嘱
            current_dt = dt
            current_orders = [cont.strip()]
    # 处理最后一组医嘱
    if current_orders:
        merged_content = f"【医嘱】{current_dt.strftime('%Y-%m-%d %H:%M')} " + "；".join(current_orders)
        merged_orders.append((current_dt, "order", merged_content))
    
    # 合并所有事件
    all_events = other_events + merged_orders
    # 再次按时间排序
    all_events.sort(key=lambda x: x[0])
    
    # 去重合并：同一时间点、同一类型的非医嘱事件合并为一条
    unique_events = []
    seen = set()
    for dt, typ, cont in all_events:
        if typ != "order":
            # 生成去重键：类型 + 内容前50个字符
            key = (typ, cont[:50])
            if key not in seen:
                seen.add(key)
                unique_events.append((dt, typ, cont))
        else:
            # 医嘱已经处理过，直接添加
            unique_events.append((dt, typ, cont))
    
    # 优先保留信息最完整的手术记录
    surgery_events = []
    final_events = []
    for event in unique_events:
        dt, typ, cont = event
        if "手术" in cont or typ in ["surgery", "procedure"]:
            surgery_events.append(event)
        else:
            final_events.append(event)
    
    # 合并后的事件列表
    merged_events = surgery_events + final_events
    return merged_events[:25]  # 最多25条

def build_input_text(record: Dict) -> str:
    """构造完整的输入文本"""
    patient = extract_patient_info(record)
    inhosp = extract_in_hosp_record(record)
    out = extract_out_hosp_record(record)
    events = collect_timeline_events(record)
    
    lines = []
    lines.append(f"【患者基本信息】性别：{patient['sex']}，年龄：{patient['age']}，入院科室：{patient['admit_dept']}，出院科室：{patient['discharge_dept']}，住院天数：{patient['days']}天")
    lines.append("")
    lines.append(f"【入院记录】\n主诉：{inhosp['chief_complaint']}\n现病史：{inhosp['present_illness']}\n既往史：{inhosp['past_history']}\n体格检查阳性发现：{inhosp['physical_abnormal']}\n专科情况：{inhosp['specialist']}\n辅助检查：{inhosp['auxiliary']}")
    lines.append("")
    if events:
        lines.append("【住院期间关键事件】（按时间顺序）")
        for dt, typ, cont in events:
            lines.append(cont)
        lines.append("")
    lines.append(f"【出院记录】\n住院简要病史：{out['summary']}\n诊疗经过：{out['treatment']}\n出院情况：{out['discharge_status']}\n入院诊断：{out['admission_diagnosis']}\n出院医嘱：{out['discharge_advice']}")
    
    return "\n".join(lines)

# ------------------------- 输出构造与依据生成 -------------------------
def clean_icd_code(code: str) -> str:
    if not code:
        return ""
    return code.split("+")[0].split("*")[0].strip()

def generate_evidence(diag_name: str, input_text: str) -> str:
    """基于关键词回溯生成依据"""
    # 提取诊断核心词（简化）
    core = re.sub(r'[（(].*?[）)]', '', diag_name)[:8]
    keywords = [core, diag_name[:6]]
    # 特殊映射
    if "贫血" in diag_name:
        keywords.append("血红蛋白")
    if "血小板" in diag_name:
        keywords.append("血小板")
    if "剖宫产" in diag_name:
        keywords.append("剖宫产")
    if "子宫破裂" in diag_name:
        keywords.append("子宫下段菲薄")
    
    sentences = re.split(r'[。！？；\n]', input_text)
    matches = []
    for sent in sentences:
        if len(sent) < 5:
            continue
        score = sum(1 for kw in keywords if kw in sent)
        if score > 0:
            matches.append((sent.strip(), score))
    matches.sort(key=lambda x: x[1], reverse=True)
    evidence = "；".join([m[0][:80] for m in matches[:2]])
    if evidence:
        return f"依据：{evidence}"
    else:
        return "依据：住院病历综合判断"

def build_output_json(record: Dict, input_text: str) -> Dict:
    """构建输出JSON（含依据）"""
    diag = record.get("Diagnoses", {})
    main = diag.get("main", {})
    others = diag.get("others", [])
    
    primary = {
        "name": main.get("name", ""),
        "code": clean_icd_code(main.get("code", "")),
        "evidence": generate_evidence(main.get("name", ""), input_text)
    }
    others_out = []
    for i, o in enumerate(others[:15]):
        others_out.append({
            "name": o.get("name", ""),
            "code": clean_icd_code(o.get("code", "")),
            "evidence": generate_evidence(o.get("name", ""), input_text),
            "ord": o.get("ord", i+1)
        })
    return {"primary": primary, "others": others_out}

# ------------------------- 系统提示词 -------------------------
SYSTEM_PROMPT = """【角色】你是一名病案编码专家，负责在患者出院时根据全部住院资料生成准确的出院诊断列表。

【任务】输入患者本次住院的完整诊疗记录，输出推荐的主要诊断和其他诊断（含诊断名称、ICD-10编码、简要依据）。

【主要诊断选择原则】
1. 三最原则：健康危害最大、消耗资源最多、住院时间最长。
2. 若行手术治疗，主要诊断应与手术适应症一致。
3. 其他诊断包括合并症、并发症、既往慢性病，按临床重要性排序。

【输出格式】严格JSON格式：{"primary": {"name": "...", "code": "...", "evidence": "..."}, "others": [{"name": "...", "code": "...", "evidence": "...", "ord": 1}]}"""

# ------------------------- 主转换函数 -------------------------
def convert_record_to_sample(record: Dict) -> Optional[Dict]:
    """将单条病历转换为训练样本"""
    if not record.get("Diagnoses"):
        return None
    input_text = build_input_text(record)
    output_json = build_output_json(record, input_text)
    return {
        "messages": [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": input_text},
            {"role": "assistant", "content": json.dumps(output_json, ensure_ascii=False, indent=2)}
        ]
    }

def convert_file(input_path: str, output_path: str, max_records: int = 10, random_sample: bool = False):
    """转换文件，支持随机抽样"""
    with open(input_path, 'r', encoding='utf-8') as f:
        data = json.load(f)
    if isinstance(data, dict) and "records" in data:
        records = data["records"]
    else:
        records = data if isinstance(data, list) else [data]
    
    # 只处理前10条记录
    records = records[:10]
    print(f"处理前 {len(records)} 条数据")
    
    count = 0
    with open(output_path, 'w', encoding='utf-8') as fout:
        for rec in records:
            sample = convert_record_to_sample(rec)
            if sample:
                fout.write(json.dumps(sample, ensure_ascii=False) + "\n")
                count += 1
    print(f"转换完成：{count} 条有效数据 -> {output_path}")

# ------------------------- 示例运行 -------------------------
if __name__ == "__main__":
    import sys
    if len(sys.argv) > 1:
        # 支持随机抽样模式
        if len(sys.argv) > 3 and sys.argv[3] == "random":
            convert_file(sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else "output.jsonl", 10, random_sample=True)
        elif len(sys.argv) > 3:
            convert_file(sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else "output.jsonl", int(sys.argv[3]))
        else:
            # 默认只处理10条数据
            convert_file(sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else "output.jsonl", 10)
    else:
        # 演示：处理样例数据（假设保存在 sample.json）
        sample_path = "sample.json"
        output_path = "discharge_sample.jsonl"
        convert_file(sample_path, output_path, 10)
        print("演示转换完成，请查看输出文件。")
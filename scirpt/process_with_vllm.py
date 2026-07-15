#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
使用vllm模型处理JSON文件中的user消息并将推理结果添加到原始结构中
支持多线程处理以提高效率
"""
import json
import requests
import time
import os
import logging
import threading
from concurrent.futures import ThreadPoolExecutor, as_completed
from datetime import datetime

# 配置日志
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s',
    handlers=[
        logging.FileHandler("vllm_process.log"),
        logging.StreamHandler()
    ]
)
logger = logging.getLogger(__name__)

# VLLM API配置
#VLLM_API_URL = "http://localhost:8800/v1/chat/completions"
VLLM_API_URL = "http://125.122.96.245:8800/v1/chat/completions"
MODEL_NAME = "qwen3-8b-icd"
MAX_TOKENS = 500
# 保存频率配置
SAVE_FREQUENCY = 500  # 每处理300条数据保存一个新文件
# 默认线程数
DEFAULT_WORKERS = 10  # 默认线程数，可通过命令行参数调整
# 指定输出目录
OUTPUT_DIR = "/Users/dingsx/Documents/outdoc/05人工智能/江西省人民/project/wenbenpingjie/data/tran-input/output"

class VLLMProcessor:
    """
    VLLM模型处理器，用于处理JSON文件中的消息并调用推理模型
    """
    
    def __init__(self, input_file, output_file=None, max_workers=DEFAULT_WORKERS):
        """
        初始化处理器
        
        Args:
            input_file: 输入JSON文件路径
            output_file: 输出JSON文件路径，如果为None则自动生成
            max_workers: 线程池最大线程数
        """
        self.input_file = input_file
        self.output_file = output_file
        # 创建输出目录（如果不存在）
        os.makedirs(OUTPUT_DIR, exist_ok=True)
        logger.info(f"输出目录: {OUTPUT_DIR}")
        
        self.data = None
        self.processed_count = 0
        self.total_count = 0
        self.max_workers = max_workers
        # 添加锁以确保多线程环境下的数据一致性
        self.lock = threading.Lock()
        self.messages_lock = threading.Lock()
        # 记录上一次保存的位置
        self.last_save_count = 0
    
    def load_json_file(self):
        """
        加载JSON文件，处理大文件时使用流式读取
        """
        try:
            logger.info(f"开始加载文件: {self.input_file}")
            
            # 由于文件可能很大，我们先尝试读取一小部分来了解结构
            with open(self.input_file, 'r', encoding='utf-8') as f:
                # 读取前1000个字符来分析结构
                partial_content = f.read(1000)
                logger.info(f"文件前1000字符内容: {partial_content[:500]}...")
                
                # 重置文件指针并读取整个文件
                f.seek(0)
                self.data = json.load(f)
            
            logger.info(f"文件加载成功，类型: {type(self.data).__name__}")
            
            # 分析数据结构
            if isinstance(self.data, list):
                self.total_count = len(self.data)
                logger.info(f"数据为列表，包含 {self.total_count} 条记录")
                if self.total_count > 0:
                    logger.info(f"第一条记录的键: {list(self.data[0].keys()) if isinstance(self.data[0], dict) else '非字典类型'}")
            elif isinstance(self.data, dict):
                logger.info(f"数据为字典，键: {list(self.data.keys())}")
                # 检查是否有messages字段
                if 'messages' in self.data:
                    logger.info(f"messages字段存在，类型: {type(self.data['messages']).__name__}")
                    if isinstance(self.data['messages'], list):
                        self.total_count = len([msg for msg in self.data['messages'] if msg.get('role') == 'user'])
                        logger.info(f"messages中包含 {self.total_count} 个user角色的消息")
            
            return True
            
        except Exception as e:
            logger.error(f"加载文件时出错: {str(e)}")
            return False
    
    def call_vllm_model(self, user_message):
        """
        调用VLLM模型进行推理
        
        Args:
            user_message: user角色的消息内容
            
        Returns:
            推理结果，如果失败返回None
        """
        try:
            payload = {
                "model": MODEL_NAME,
                "messages": [
                    {"role": "user", "content": user_message}
                ],
                "max_tokens": MAX_TOKENS
            }
            
            headers = {
                "Content-Type": "application/json"
            }
            
            logger.info(f"正在调用VLLM模型，消息长度: {len(user_message)} 字符")
            start_time = time.time()
            
            response = requests.post(
                VLLM_API_URL,
                headers=headers,
                json=payload,
                timeout=60  # 设置超时时间为60秒
            )
            
            response_time = time.time() - start_time
            logger.info(f"VLLM模型调用完成，耗时: {response_time:.2f} 秒")
            
            if response.status_code == 200:
                result = response.json()
                # 提取助手回复内容
                if 'choices' in result and result['choices']:
                    assistant_message = result['choices'][0]['message']['content']
                    logger.info(f"成功获取推理结果，长度: {len(assistant_message)} 字符")
                    return assistant_message
                else:
                    logger.warning("VLLM返回结果中没有有效的choices字段")
                    return None
            else:
                logger.error(f"VLLM模型调用失败，状态码: {response.status_code}, 响应: {response.text}")
                return None
                
        except Exception as e:
            logger.error(f"调用VLLM模型时发生异常: {str(e)}")
            return None
    
    def process_data(self):
        """
        处理数据，调用模型并更新消息结构
        使用线程池进行并行处理
        """
        if not self.data:
            logger.error("数据未加载，请先调用load_json_file方法")
            return False
        
        try:
            logger.info(f"开始处理数据，使用 {self.max_workers} 个线程...")
            
            # 收集所有需要处理的messages组
            messages_groups = []
            
            if isinstance(self.data, list):
                # 如果数据是列表，假设每个元素都有messages字段
                for i, item in enumerate(self.data):
                    if isinstance(item, dict) and 'messages' in item:
                        messages_groups.append((i, item['messages']))
            elif isinstance(self.data, dict) and 'messages' in self.data:
                # 如果数据是字典且有messages字段
                messages_groups.append((0, self.data['messages']))
            else:
                logger.warning("数据结构不符合预期，无法识别messages字段")
                return False
            
            # 使用线程池并行处理
            with ThreadPoolExecutor(max_workers=self.max_workers) as executor:
                # 提交所有任务
                future_to_messages = {
                    executor.submit(self._process_messages, messages_group[1]): messages_group 
                    for messages_group in messages_groups
                }
                
                # 处理完成的任务
                for future in as_completed(future_to_messages):
                    messages_group = future_to_messages[future]
                    try:
                        future.result()  # 获取结果，捕获可能的异常
                        logger.info(f"成功处理第 {messages_group[0] + 1}/{len(messages_groups)} 组消息")
                    except Exception as e:
                        logger.error(f"处理第 {messages_group[0] + 1} 组消息时出错: {str(e)}")
            
            logger.info(f"数据处理完成，共处理 {self.processed_count} 个user消息")
            return True
            
        except Exception as e:
            logger.error(f"处理数据时出错: {str(e)}")
            return False
    
    def _process_messages(self, messages):
        """
        处理messages数组中的user消息
        在多线程环境下安全运行

        Args:
            messages: messages数组
        """
        if not isinstance(messages, list):
            logger.warning("messages不是列表类型")
            return
        
        # 复制消息列表，避免在迭代过程中修改列表导致问题
        messages_copy = messages.copy()
        
        for i, msg in enumerate(messages_copy):
            if isinstance(msg, dict) and msg.get('role') == 'user':
                # 在多线程环境下，检查是否已有回复需要加锁
                with self.messages_lock:
                    # 检查下一条消息是否已经是assistant角色
                    has_reply = False
                    for j, m in enumerate(messages):
                        if m is msg and j + 1 < len(messages) and messages[j + 1].get('role') == 'pre':
                            has_reply = True
                            break
                    
                    if has_reply:
                        logger.info(f"消息已经有对应的assistant回复，跳过")
                        continue
                    
                    user_content = msg.get('content', '')
                    thread_id = threading.get_ident()
                    logger.info(f"线程 {thread_id} 处理user消息，内容长度: {len(user_content)} 字符")
                
                # 调用VLLM模型获取推理结果
                assistant_content = self.call_vllm_model(user_content)
                
                if assistant_content:
                    # 将推理结果添加到原始messages结构中
                    assistant_msg = {
                        "role": "pre",
                        "content": assistant_content
                    }
                    
                    # 在多线程环境下修改messages列表需要加锁
                    with self.messages_lock:
                        # 再次查找原始消息的位置（因为可能被其他线程修改）
                        original_index = -1
                        for j, original_msg in enumerate(messages):
                            if original_msg is msg:  # 比较对象引用
                                original_index = j
                                break
                        
                        # 再次检查是否已有回复
                        if original_index != -1 and original_index + 1 < len(messages) and messages[original_index + 1].get('role') == 'pre':
                            logger.info(f"其他线程已为该消息添加回复，跳过")
                            continue
                        
                        if original_index != -1:
                            messages.insert(original_index + 1, assistant_msg)
                            
                            # 使用锁保护计数器和保存逻辑
                            with self.lock:
                                self.processed_count += 1
                                current_count = self.processed_count
                                logger.info(f"线程 {thread_id} 成功添加assistant回复，累计处理: {current_count}")
                                
                                # 计算下一个应该保存的批次位置
                                next_save_point = (self.last_save_count // SAVE_FREQUENCY + 1) * SAVE_FREQUENCY
                                
                                # 当达到或超过下一个保存点时进行保存
                                if current_count >= next_save_point:
                                    batch_index = current_count // SAVE_FREQUENCY
                                    logger.info(f"已处理 {current_count} 条消息，达到保存点 {next_save_point}，正在保存批次 {batch_index}...")
                                    # 保存结果时需要确保数据一致性
                                    if self.save_results(batch=True, batch_index=batch_index):
                                        # 只有保存成功后才更新最后保存位置
                                        self.last_save_count = current_count
                                        logger.info(f"批次 {batch_index} 保存成功，更新最后保存位置为 {self.last_save_count}")
                                    else:
                                        logger.error(f"批次 {batch_index} 保存失败，将在后续尝试重新保存")
                        else:
                            logger.warning("在原始messages列表中找不到对应的user消息")
                
                # 添加短暂延迟，避免频繁调用API
                time.sleep(1)
    
    def save_results(self, batch=False, batch_index=None):
        """
        保存处理后的结果到JSON文件
        在多线程环境下安全保存

        Args:
            batch: 是否为批次保存
            batch_index: 批次索引（从1开始）
            
        Returns:
            是否保存成功
        """
        if not self.data:
            logger.error("没有数据可保存")
            return False
        
        # 生成临时文件名以避免文件写入过程中的冲突
        temp_file = None
        output_file = None
        
        try:
            # 确定输出文件名
            base_name = os.path.splitext(os.path.basename(self.input_file))[0]
            
            if batch and batch_index is not None:
                # 批次保存，生成带索引的文件名
                output_file = os.path.join(OUTPUT_DIR, f"{base_name}_batch_{batch_index}.json")
                temp_file = output_file + ".tmp"
            else:
                # 最终保存，生成带'final'标记的文件名
                output_file = os.path.join(OUTPUT_DIR, f"{base_name}_final.json")
                temp_file = output_file + ".tmp"
            
            logger.info(f"准备保存结果到文件: {output_file}，使用临时文件: {temp_file}")
            
            # 先写入临时文件
            with open(temp_file, 'w', encoding='utf-8') as f:
                # 对于大文件，可以考虑不使用indent来减少文件大小和写入时间
                json.dump(self.data, f, ensure_ascii=False, indent=2)
            
            # 确保临时文件写入完成并刷新到磁盘
            # 使用已导入的os模块
            os.sync()
            
            # 检查临时文件是否创建成功
            if not os.path.exists(temp_file):
                raise Exception(f"临时文件创建失败: {temp_file}")
            
            # 检查临时文件大小
            temp_size = os.path.getsize(temp_file) / 1024
            logger.info(f"临时文件写入完成，大小: {temp_size:.2f} KB")
            
            # 如果目标文件已存在，先备份
            if os.path.exists(output_file):
                backup_file = output_file + ".backup"
                os.replace(output_file, backup_file)
                logger.info(f"已备份现有文件到: {backup_file}")
            
            # 使用原子操作替换文件
            os.replace(temp_file, output_file)
            
            # 验证文件是否成功保存
            if os.path.exists(output_file):
                final_size = os.path.getsize(output_file) / 1024
                logger.info(f"结果保存成功: {output_file}，文件大小: {final_size:.2f} KB")
                return True
            else:
                raise Exception(f"文件保存后验证失败，目标文件不存在: {output_file}")
            
        except Exception as e:
            logger.error(f"保存结果到 {output_file} 时出错: {str(e)}")
            # 清理临时文件
            if temp_file and os.path.exists(temp_file):
                try:
                    os.remove(temp_file)
                    logger.info(f"已清理临时文件: {temp_file}")
                except:
                    pass
            return False
        finally:
            # 确保没有残留的临时文件
            if temp_file and os.path.exists(temp_file):
                try:
                    os.remove(temp_file)
                except:
                    logger.warning(f"无法清理临时文件: {temp_file}")
    
    def run(self):
        """
        运行完整的处理流程

        Returns:
            是否成功完成处理
        """
        logger.info(f"===== VLLM处理开始 =====")
        start_time = time.time()
        
        success = False
        try:
            # 加载文件
            if not self.load_json_file():
                raise Exception("文件加载失败")
            
            # 初始化保存计数器
            self.last_save_count = 0
            logger.info(f"初始化保存计数器: last_save_count = {self.last_save_count}")
            
            # 处理数据
            if not self.process_data():
                raise Exception("数据处理失败")
            
            # 检查是否有未保存的数据（最后一批不足SAVE_FREQUENCY条的记录）
            if self.processed_count > 0 and self.processed_count > self.last_save_count:
                remaining_count = self.processed_count - self.last_save_count
                logger.info(f"检测到未保存的数据，准备保存最后一批结果（处理了 {remaining_count} 条记录）")
                if not self.save_results():
                    # 即使最后保存失败，我们仍然返回成功，因为数据已经处理完成
                    # 只是最终保存有问题
                    logger.warning("最终结果保存失败，但数据处理已完成")
            
            # 记录保存的统计信息
            with self.lock:
                saved_batches = self.last_save_count // SAVE_FREQUENCY
                logger.info(f"处理完成统计: 总处理消息数={self.processed_count}, 成功保存批次={saved_batches}, 最后保存位置={self.last_save_count}")
            
            success = True
            
        except Exception as e:
            logger.error(f"处理流程失败: {str(e)}")
            # 如果发生异常，尝试保存当前已处理的数据
            try:
                if self.processed_count > 0:
                    logger.info(f"尝试保存已处理的 {self.processed_count} 条消息")
                    self.save_results()
            except:
                logger.error("异常后的数据保存也失败了")
        finally:
            total_time = time.time() - start_time
            logger.info(f"===== VLLM处理结束，总耗时: {total_time:.2f} 秒，成功处理: {self.processed_count} 个消息 =====")
            
        return success

def main():
    """
    主函数，处理命令行参数并运行处理器
    """
    import argparse
    
    parser = argparse.ArgumentParser(description='使用VLLM模型处理JSON文件中的user消息')
    parser.add_argument('--input', '-i', 
                       default='/Users/dingsx/Documents/outdoc/05人工智能/江西省人民/project/wenbenpingjie/data/tran-input/combined_sampled_data_converted.json',
                       help='输入JSON文件路径')
    parser.add_argument('--output', '-o',
                       help='输出JSON文件路径（可选）')
    parser.add_argument('--workers', '-w', type=int, default=DEFAULT_WORKERS,
                       help=f'处理线程数，默认: {DEFAULT_WORKERS}')
    
    args = parser.parse_args()
    
    # 检查输入文件是否存在
    if not os.path.exists(args.input):
        print(f"错误：输入文件不存在: {args.input}")
        return 1
    
    # 检查线程数参数
    if args.workers <= 0:
        print(f"错误：线程数必须大于0，当前值: {args.workers}")
        return 1
    
    logger.info(f"将使用 {args.workers} 个线程进行处理")
    
    # 创建处理器实例
    processor = VLLMProcessor(args.input, args.output, max_workers=args.workers)
    
    # 运行处理
    if processor.run():
        print("处理成功完成！")
        return 0
    else:
        print("处理失败，请查看日志了解详细信息。")
        return 1

if __name__ == "__main__":
    exit(main())
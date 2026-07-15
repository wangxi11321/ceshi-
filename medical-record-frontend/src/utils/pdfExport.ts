/**
 * PDF 导出工具函数
 * 用于将出院记录导出为 PDF 文件
 */

import jsPDF from 'jspdf';
import html2canvas from 'html2canvas';

/**
 * 导出元素为 PDF
 * @param elementId - 要导出的 DOM 元素 ID
 * @param fileName - 导出的文件名
 */
export const exportToPDF = async (elementId: string, fileName: string = '出院记录.pdf'): Promise<void> => {
  const element = document.getElementById(elementId);
  if (!element) {
    throw new Error('未找到要导出的元素');
  }

  try {
    // 创建 canvas
    const canvas = await html2canvas(element, {
      scale: 2,
      useCORS: true,
      logging: false,
      backgroundColor: '#ffffff',
    });

    // 获取 canvas 尺寸
    const imgWidth = 210; // A4 宽度 (mm)
    const pageHeight = 297; // A4 高度 (mm)
    const imgHeight = (canvas.height * imgWidth) / canvas.width;

    // 创建 PDF
    const pdf = new jsPDF('p', 'mm', 'a4');

    // 计算需要多少页
    let heightLeft = imgHeight;
    let position = 0;

    // 将 canvas 转为图片数据
    const imgData = canvas.toDataURL('image/png');

    // 添加第一页
    pdf.addImage(imgData, 'PNG', 0, position, imgWidth, imgHeight);
    heightLeft -= pageHeight;

    // 如果内容超过一页，添加更多页
    while (heightLeft > 0) {
      position = heightLeft - imgHeight;
      pdf.addPage();
      pdf.addImage(imgData, 'PNG', 0, position, imgWidth, imgHeight);
      heightLeft -= pageHeight;
    }

    // 保存 PDF
    pdf.save(fileName);
  } catch (error) {
    console.error('PDF 导出失败:', error);
    throw error;
  }
};

/**
 * 使用纯文本方式导出 PDF
 * 适用于简单的文本内容导出
 */
export const exportTextToPDF = (
  title: string,
  content: string,
  fileName: string = '出院记录.pdf'
): void => {
  const pdf = new jsPDF('p', 'mm', 'a4');

  // 设置中文字体（使用默认字体）
  pdf.setFont('helvetica');

  // 标题
  pdf.setFontSize(18);
  pdf.text(title, 105, 20, { align: 'center' });

  // 内容
  pdf.setFontSize(12);
  const splitContent = pdf.splitTextToSize(content, 180);
  pdf.text(splitContent, 15, 40);

  // 保存
  pdf.save(fileName);
};

export default exportToPDF;

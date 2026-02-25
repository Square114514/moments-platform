/**
 * 格式化发布时间
 * @param {string} publishTime 发布时间字符串 (YYYY-MM-DD HH:mm:ss 格式或 YYYY-MM-DD 格式)
 * @returns {string} 格式化后的时间文本
 * 
 * 显示规则：
 * - 1分钟内：显示"刚刚"
 * - 1小时内：显示"几分钟前"（如"15分钟前"）
 * - 24小时内：显示"几小时前"（如"3小时前"）
 * - 昨天：显示"昨天 HH:mm"
 * - 前天：显示"前天 HH:mm"
 * - 今天（超过24小时但同一天）：显示"今天 HH:mm"
 * - 更早的日期：显示具体日期（YYYY-MM-DD 格式）
 */
export const formatPublishTime = (publishTime) => {
  if (!publishTime) return '';
  
  const publishDateStr = publishTime.slice(0, 10);
  const timeStr = publishTime.slice(11, 16); // HH:mm
  const [pubYear, pubMonth, pubDay] = publishDateStr.split('-').map(Number);
  
  const publishDateTime = new Date(publishTime);
  const now = new Date();
  
  const diffMs = now - publishDateTime;
  const diffMinutes = Math.floor(diffMs / (1000 * 60));
  const diffHours = Math.floor(diffMs / (1000 * 60 * 60));
  const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));

  if (diffMinutes < 60) {
    if (diffMinutes <= 0) return '刚刚';
    return `${diffMinutes}分钟前`;
  }
  
  if (diffHours < 24) {
    return `${diffHours}小时前`;
  }
  
  if (diffDays === 1) {
    return `昨天 ${timeStr}`;
  }
  
  if (diffDays === 2) {
    return `前天 ${timeStr}`;
  }
  
  const todayYear = now.getFullYear();
  const todayMonth = now.getMonth() + 1;
  const todayDay = now.getDate();
  
  if (pubYear === todayYear && pubMonth === todayMonth && pubDay === todayDay) {
    return `今天 ${timeStr}`;
  }
  
  return publishDateStr;
};

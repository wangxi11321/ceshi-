# Examination Report Query Specification

## Requirement
Query all examination reports using existing entity fields:
- patId (患者ID)
- examTime (检查时间)
- examItem (检查项目)
- bodyPart (检查部位)
- conclusion (检查结论)

## Data Sources
1. **ExamResult** entity fields:
   - patId
   - examTime
   - examItem
2. **RisResults** entity fields:
   - bodyPart
   - conclusion
3. Existing mappers:
   - ExamResultMapper.xml
   - RisReportMapper.xml

## Technical Approach
1. Use existing entity fields without modification
2. Implement repository method joining ExamResult and RisResults
3. Return Map<String, Object> or existing DTOs without creating new ones

## SQL Query
```sql
SELECT 
    e.pat_id as patId,
    e.exam_time as examTime,
    e.exam_item as examItem,
    r.body_part as bodyPart,
    r.conclusion as conclusion
FROM exam_result e
LEFT JOIN ris_results r ON e.exam_no = r.exam_no
```

## Implementation
1. Add query method to existing repository
2. Use existing service layer for business logic
3. No new DTOs required - use existing entities or Map results
# Medical Record Export Optimization Specification

## Requirement Scenario
Optimize the medical record export interface (`MedicalRecordExportController.java L42-67`) to handle 6-month data exports without causing database performance issues (Hang/Deadlock).

## Current Implementation Analysis
1. **Controller Flow**:
   - Receives date range parameters
   - Initiates async export via `CompletableFuture.runAsync`
   - Returns immediate response while processing continues

2. **Service Layer**:
   - Validates date range
   - Calculates month range between dates
   - Processes records month by month
   - Writes JSON files

3. **Database Operations**:
   - Queries patient data by date range (`PatientMapper.xml`)
   - Queries related medical records (`EmrRecordMapper.xml`)
   - Uses SQL Server with `nolock` hints

## Performance Bottlenecks
1. **Data Volume**:
   - 6 months of medical records could contain thousands of patients
   - Each patient has multiple related records (EMR, procedures, etc.)

2. **Query Patterns**:
   - Current implementation loads all patient IDs for the date range first
   - Then fetches all related records in separate queries
   - No pagination or streaming for large result sets

3. **Memory Usage**:
   - Entire result sets loaded into memory before processing
   - No chunking or streaming of data

## Proposed Solutions

### 1. Streaming Data Processing
- Implement chunked processing of patient records
- Process patients in batches (e.g., 100 at a time)
- Use MyBatis cursor for streaming large result sets

### 2. SQL Optimization
- Add composite index on discharge/admission dates:
  ```sql
  CREATE INDEX IX_CPOE_BRSYK_CYRQ_RYRQ ON CISDB.dbo.CPOE_BRSYK(CYRQ, RYRQ)
  ```
- Optimize queries to use date range indexes

### 3. Asynchronous Processing Enhancement
- Implement proper job queue with progress tracking
- Add retry mechanism for failed chunks
- Implement backpressure to prevent memory overload

### 4. Error Handling
- Add timeout for database operations
- Implement circuit breaker pattern
- Add deadlock retry logic

## Implementation Plan
1. **Controller Changes**:
   - Keep async response pattern
   - Add job tracking endpoint

2. **Service Layer Changes**:
   - Implement chunked processing
   - Add streaming data support
   - Enhance error handling

3. **DAO Layer Changes**:
   - Add cursor-based queries
   - Optimize SQL with proper indexing

## Expected Outcomes
1. Stable export process for 6-month date ranges
2. Reduced memory footprint
3. Prevent database deadlocks
4. Maintain existing functionality
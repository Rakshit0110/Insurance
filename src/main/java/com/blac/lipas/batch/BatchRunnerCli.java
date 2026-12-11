package com.blac.lipas.batch;

import com.blac.lipas.model.BatchRun;
import com.blac.lipas.util.DateUtil;
import java.time.LocalDate;

/**
 * Command-line batch runner for scheduled operations (e.g. cron / autosys).
 * Usage: java -Dlipas.db.config=/path/to/database.properties -cp ... com.blac.lipas.batch.BatchRunnerCli <JOB_NAME> [yyyy-MM-dd]
 */
public class BatchRunnerCli {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: BatchRunnerCli <JOB_NAME> [yyyy-MM-dd]");
            System.err.println("Jobs: PREMIUM_DUE_BATCH, LAPSE_BATCH, MATURITY_DUE_BATCH, BONUS_ALLOCATION_BATCH, DAILY_COLLECTION_BATCH, RECONCILIATION_BATCH");
            System.exit(1);
        }
        String jobName = args[0].trim().toUpperCase();
        LocalDate busDate = args.length >= 2 ? DateUtil.parseDate(args[1]) : null;
        BatchJobService service = new BatchJobService();
        BatchRun run = service.runJob(jobName, busDate, "BATCH_CLI");
        if (run == null) {
            System.err.println("Batch run failed to record.");
            System.exit(2);
        }
        System.out.println("BatchRun ID=" + run.getBatchRunId()
                + " Job=" + run.getJobName()
                + " Status=" + run.getStatus()
                + " Read=" + run.getRecordsRead()
                + " Processed=" + run.getRecordsProcessed()
                + " Skipped=" + run.getRecordsSkipped()
                + " Failed=" + run.getRecordsFailed()
                + " Summary=" + run.getSummaryMessage());
    }
}

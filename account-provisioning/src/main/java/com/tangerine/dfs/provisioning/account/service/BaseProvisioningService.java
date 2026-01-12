package com.tangerine.dfs.provisioning.account.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseProvisioningService<T, ID> {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    /**
     * Standardized batch generation with error handling.
     * Guaranteed to continue processing even if individual items fail.
     */
    public void generateBatch(int count) {
        log.info("Generating {} records synchronously...", count);

        for (int i = 0; i < count; i++) {
            try {
                generateSingle();
            } catch (Exception e) {
                log.error("Error generating single record (attempt {}/{}): {}", i + 1, count, e.getMessage());
                // Continue to next item
            }
        }

        log.info("Successfully processed generation request.");
    }

    /**
     * Generate a single record.
     * Implementation should handle external calls and persistence.
     */
    public abstract T generateSingle();

    /**
     * Consume a single record (move from NEW to IN_USE).
     */
    public abstract T consumeSingle();

    /**
     * Retire a record (Delete or Recycle).
     */
    public abstract void recycleRecord(ID id);
}

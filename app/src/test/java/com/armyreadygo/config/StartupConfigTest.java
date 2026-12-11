/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.config;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for StartupConfig bootstrap properties parsing and validation.
 */
public class StartupConfigTest {

    @Test
    public void testLoadValidBootstrapProperties() {
        String sampleProps = "db.name=army_ready_go.db\n"
                + "db.version=2\n"
                + "db.foreign.keys.enabled=true\n"
                + "db.seed.enabled=true\n"
                + "db.seed.asset.path=sql/seed_defaults.sql\n"
                + "startup.default.plan.id=aft_2mile_prep\n"
                + "logging.level=DEBUG\n";

        InputStream stream = new ByteArrayInputStream(sampleProps.getBytes(StandardCharsets.UTF_8));
        StartupConfig config = StartupConfig.loadFromStream(stream);

        assertEquals("army_ready_go.db", config.getDatabaseName());
        assertEquals(2, config.getDatabaseVersion());
        assertTrue(config.isForeignKeysEnabled());
        assertTrue(config.isSeedEnabled());
        assertEquals("sql/seed_defaults.sql", config.getSeedAssetPath());
        assertEquals("aft_2mile_prep", config.getDefaultPlanId());
        assertEquals("DEBUG", config.getLoggingLevel());
    }

    @Test
    public void testFallbackDefaultsWhenPropertiesEmpty() {
        InputStream stream = new ByteArrayInputStream("".getBytes(StandardCharsets.UTF_8));
        StartupConfig config = StartupConfig.loadFromStream(stream);

        assertEquals("army_ready_go.db", config.getDatabaseName());
        assertEquals(2, config.getDatabaseVersion());
        assertTrue(config.isForeignKeysEnabled());
        assertTrue(config.isSeedEnabled());
        assertEquals("couch_to_2k", config.getDefaultPlanId());
    }

    @Test
    public void testDisableSeedFlagIsRespected() {
        String sampleProps = "db.seed.enabled=false\n";
        InputStream stream = new ByteArrayInputStream(sampleProps.getBytes(StandardCharsets.UTF_8));
        StartupConfig config = StartupConfig.loadFromStream(stream);

        assertFalse(config.isSeedEnabled());
    }

    @Test(expected = IllegalStateException.class)
    public void testInvalidDatabaseVersionThrowsActionableError() {
        String badProps = "db.version=not_a_number\n";
        InputStream stream = new ByteArrayInputStream(badProps.getBytes(StandardCharsets.UTF_8));
        StartupConfig.loadFromStream(stream);
    }
}

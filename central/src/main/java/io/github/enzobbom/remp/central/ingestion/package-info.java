/**
 * Ingestion module: consumes, deserializes, and validates MonitoringEvents, handles failures, and coordinates offset acknowledgement.
 */
@ApplicationModule(displayName = "Ingestion")
package io.github.enzobbom.remp.central.ingestion;

import org.springframework.modulith.ApplicationModule;

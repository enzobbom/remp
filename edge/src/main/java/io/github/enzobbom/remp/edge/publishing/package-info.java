/**
 * Publishing module: turns detected problems into MonitoringEvents and sends them to Kafka, owning each event until Kafka confirms it.
 */
@ApplicationModule(displayName = "Publishing")
package io.github.enzobbom.remp.edge.publishing;

import org.springframework.modulith.ApplicationModule;

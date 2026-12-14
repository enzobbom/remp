package io.github.enzobbom.remp.central;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class CentralModularityTest {
    private static final ApplicationModules MODULES = ApplicationModules.of(CentralApplication.class);

    @Test
    void applicationModules_shouldContainTheModulesOfCentral() {
        List<String> moduleNames = MODULES.stream()
                .map(module -> module.getIdentifier().toString())
                .toList();

        assertThat(moduleNames).containsExactlyInAnyOrder("ingestion", "persistence");
    }

    @Test
    void applicationModules_shouldRespectModuleBoundaries() {
        MODULES.verify();
    }
}

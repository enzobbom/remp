package io.github.enzobbom.remp.edge;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class EdgeModularityTest {
    private static final ApplicationModules MODULES = ApplicationModules.of(EdgeApplication.class);

    @Test
    void applicationModules_shouldContainTheModulesOfEdge() {
        List<String> moduleNames = MODULES.stream()
                .map(module -> module.getIdentifier().toString())
                .toList();

        assertThat(moduleNames).containsExactlyInAnyOrder("acquisition", "processing", "publishing");
    }

    @Test
    void applicationModules_shouldRespectModuleBoundaries() {
        MODULES.verify();
    }
}

package io.github.enzobbom.remp.demoui;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class DemoUiModularityTest {
    private static final ApplicationModules MODULES = ApplicationModules.of(DemoUiApplication.class);

    @Test
    void applicationModules_shouldContainTheModulesOfDemoUi() {
        List<String> moduleNames = MODULES.stream()
                .map(module -> module.getIdentifier().toString())
                .toList();

        assertThat(moduleNames).containsExactlyInAnyOrder("control", "demoevents", "health");
    }

    @Test
    void applicationModules_shouldRespectModuleBoundaries() {
        MODULES.verify();
    }
}

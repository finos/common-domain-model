/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
package org.finos.cdm.example.functions;

import jakarta.inject.Inject;
import org.finos.cdm.example.AbstractExampleTest;
import org.junit.jupiter.api.Test;

class FixedRateCalculationWithFunctionTest extends AbstractExampleTest {

    @Inject
    private FixedRateCalculationWithFunction fixedRate;

    @Test
    void shouldRunWithoutExceptions() {
        fixedRate.run();
    }
}
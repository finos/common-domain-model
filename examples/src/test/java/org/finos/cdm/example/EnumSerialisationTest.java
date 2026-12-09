/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
package org.finos.cdm.example;

import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

class EnumSerialisationTest extends AbstractExampleTest {

    @Inject
    private EnumSerialisation enumSerialisation;

    @Test
    void shouldRunWithoutExceptions() {
        enumSerialisation.run();
    }

}
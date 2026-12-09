/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
package cdm.base.datetime.functions;

import javax.inject.Inject;
import com.rosetta.model.lib.records.Date;
import org.finos.cdm.functions.AbstractFunctionTest;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdjustDateToPrecedingBusinessDayTest extends AbstractFunctionTest {

    @Inject
    private AdjustDateToPrecedingBusinessDay func;

    @Test
    void shouldReturnSameDateWhenDateIsABusinessDay() {
        List<Date> nonBusinessDays = Arrays.asList(Date.of(2024, 1, 15));
        Date result = func.evaluate(Date.of(2024, 1, 16), nonBusinessDays);
        assertEquals(Date.of(2024, 1, 16), result);
    }

    @Test
    void shouldReturnPreviousDayWhenDateIsNonBusinessDay() {
        List<Date> nonBusinessDays = Arrays.asList(Date.of(2024, 1, 15));
        Date result = func.evaluate(Date.of(2024, 1, 15), nonBusinessDays);
        assertEquals(Date.of(2024, 1, 14), result);
    }

    @Test
    void shouldSkipMultipleConsecutiveNonBusinessDays() {
        List<Date> nonBusinessDays = Arrays.asList(Date.of(2024, 1, 15), Date.of(2024, 1, 16));
        Date result = func.evaluate(Date.of(2024, 1, 16), nonBusinessDays);
        assertEquals(Date.of(2024, 1, 14), result);
    }

    @Test
    void shouldReturnSameDateWhenNonBusinessDayListIsEmpty() {
        Date result = func.evaluate(Date.of(2024, 1, 15), Collections.emptyList());
        assertEquals(Date.of(2024, 1, 15), result);
    }
}

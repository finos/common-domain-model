/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
package cdm.base.datetime.functions;


import cdm.base.datetime.BusinessCenters;
import javax.inject.Inject;
import com.rosetta.model.lib.records.Date;
import org.finos.cdm.functions.AbstractFunctionTest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static cdm.base.datetime.functions.BusinessCenterHolidaysTestData.LONDON_TARGET_BC;
import static cdm.base.datetime.functions.BusinessCenterHolidaysTestData.TARGET_BC;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class IsBusinessDayTest extends AbstractFunctionTest {

    @Inject
    private GetAllBusinessCenters businessCentersFunc;

    @Inject
    private IsBusinessDay func;

    @Test
    void shouldGetResult() {
        List<String> londonTargetBc = getBusinessCenters(LONDON_TARGET_BC);
        assertEquals(Boolean.TRUE, func.evaluate(Date.of(2021,12, 20), londonTargetBc));
        assertEquals(Boolean.FALSE, func.evaluate(Date.of(2021,12, 19), londonTargetBc));
        assertEquals(Boolean.FALSE, func.evaluate(Date.of(2021,12, 27), londonTargetBc));
        assertEquals(Boolean.FALSE, func.evaluate(Date.of(2021,12, 28), londonTargetBc));

        List<String> targetBc = getBusinessCenters(TARGET_BC);
        assertEquals(Boolean.TRUE, func.evaluate(Date.of(2021,12, 27), targetBc));
    }

    private List<String> getBusinessCenters(BusinessCenters businessCenters) {
        return businessCentersFunc.evaluate(businessCenters);
    }
}

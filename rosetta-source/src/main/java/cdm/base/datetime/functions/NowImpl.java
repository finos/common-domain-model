/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
package cdm.base.datetime.functions;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

public class NowImpl extends Now {

	@Override
	protected ZonedDateTime doEvaluate() {
		return ZonedDateTime.now(ZoneOffset.UTC)
				.truncatedTo(ChronoUnit.SECONDS);
	}
}

/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
package cdm.base.datetime.functions;

import com.rosetta.model.lib.records.Date;

import java.time.LocalDate;

public class TodayImpl extends Today {

	@Override
	protected Date doEvaluate() {
		return Date.of(LocalDate.now());
	}
}

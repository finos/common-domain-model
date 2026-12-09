/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
package org.finos.cdm.example.util;

import com.google.inject.Guice;
import com.google.inject.Injector;
import org.finos.cdm.example.DemoCdmRuntimeModule;

public abstract class AbstractExample {

	private Injector injector;

	public void run() {
		createInjectorAndInject();
		example();
	}

	protected void createInjectorAndInject() {
		injector = Guice.createInjector(new DemoCdmRuntimeModule());
		injector.injectMembers(this);
	}

	public abstract void example();
}

/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
package org.finos.cdm;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.util.Modules;
import com.regnosys.rosetta.RosettaStandaloneSetup;
import com.regnosys.testing.RosettaTestingInjectorProvider;
import com.regnosys.testing.RosettaTestingModule;

public class CdmRuntimeModuleTesting extends CdmRuntimeModule {

    @Override
    protected void configure() {
        super.configure();
        install(new RosettaTestingModule());
    }

    public static class InjectorProvider extends RosettaTestingInjectorProvider {
        @Override
        protected Injector internalCreateInjector() {
            return new RosettaStandaloneSetup() {
                @Override
                public Injector createInjector() {
                    return Guice.createInjector(Modules.override(createRuntimeModule()).with(new CdmRuntimeModule()));
                }
            }.createInjectorAndDoEMFRegistration();
        }
    }
}

/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
package org.finos.cdm.example.codelist.impl;

import cdm.base.staticdata.codelist.functions.LoadCodeList;
import com.google.inject.AbstractModule;

public class CustomCodelistRuntimeModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(LoadCodeList.class).to(LoadCodeListCustomImpl.class);
    }
}

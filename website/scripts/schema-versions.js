/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
/**
 * Centralized CDM schema version configuration
 * Update this file when new CDM versions are released
 */

const config = {
  // Versions to download and make available
  versions: [
    { version: '7.0.0', urlPath: '7.0', status: 'Latest' },
    { version: '6.0.0', urlPath: '6.0', status: 'Previous' },
    { version: '5.20.0', urlPath: '5.20', status: 'Previous' },
    { version: '5.13.0', urlPath: '5.13', status: 'Previous' },
  ],
  
  // Maven repository details
  mavenUrl: 'https://repo1.maven.org/maven2/org/finos/cdm/cdm-json-schema',
};

// Support both CommonJS (Node scripts) and ES modules (React)
module.exports = config;
module.exports.default = config;

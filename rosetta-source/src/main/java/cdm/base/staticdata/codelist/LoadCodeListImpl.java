/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
package cdm.base.staticdata.codelist;

import cdm.base.staticdata.codelist.functions.LoadCodeList;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.regnosys.rosetta.common.serialisation.RosettaObjectMapper;
import com.regnosys.rosetta.common.util.ClassPathUtils;
import com.regnosys.rosetta.common.util.UrlUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LoadCodeListImpl extends LoadCodeList {

    /** Directory path where JSON CodeLists are stored inside the resources. */
    private static final String CODELIST_COLLECTION_PATH = "codelist/json";

    private static final Logger logger = LoggerFactory.getLogger(LoadCodeListImpl.class);
    private static final ObjectMapper mapper = RosettaObjectMapper.getNewRosettaObjectMapper();

    /** Cache to store loaded CodeLists to avoid redundant file reads. */
    private static final Cache<String, CodeList> cache = CacheBuilder.newBuilder()
            .maximumSize(15) //Limits the number of entries; evicts least-recently-used (LRU) when full
            .build();

    @Override
    protected CodeList.CodeListBuilder doEvaluate(String domain) {
        try {
            return loadCodeList(domain).toBuilder();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Loads a CodeList JSON file corresponding to the given domain.
     *
     * @param domain The domain name used to identify the relevant CodeList file.
     * @return The deserialized CodeList object.
     * @throws IOException If an error occurs while reading the file.
     */
    private static synchronized CodeList loadCodeList(String domain) throws IOException {

        CodeList codeList = cache.getIfPresent(domain);
        if (codeList != null) return codeList;

        // Retrieve the list of available CodeList JSON files. Scanning the class path opens the jar file system
        // the resources are read from, which throws when two threads reach it at once, hence synchronized.
        List<Path> codeListPaths = ClassPathUtils.findPathsFromClassPath(Collections.singletonList(CODELIST_COLLECTION_PATH), ".*\\.json", Optional.empty(), LoadCodeListImpl.class.getClassLoader());

        // Find the first JSON file whose name contains the given domain
        Pattern pattern = Pattern.compile("^(.*?)/(codelist/json/" + Pattern.quote(domain.toLowerCase()) + "-\\d+-\\d+\\.json)$");
        String match = codeListPaths.stream()
                .map(p -> pattern.matcher(UrlUtils.toPortableString(p)))
                .filter(Matcher::matches)
                .findFirst()
                .map(m -> m.group(2))
                .orElseThrow(() -> new FileNotFoundException("No matching CodeList found for: " + domain));

        // Load the JSON resource as a CodeList and save cache
        URL url = LoadCodeListImpl.class.getClassLoader().getResource(match);
        if (url == null) throw new FileNotFoundException("No matching CodeList found for: " + domain);
        codeList = mapper.readValue(url, CodeList.class);
        logger.debug("Saving cache for {} with version {} and {} codes",
                domain, codeList.getIdentification().getVersion(), codeList.getCodes().size());
        cache.put(domain, codeList);
        return codeList;
    }
}
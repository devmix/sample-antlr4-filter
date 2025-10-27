/*
 * Copyright (c) 2025, tekBlueprint, Sergey Grachev <sergey.grachev@yahoo.com>
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.github.devmix.sample.filter.antlr4;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.github.devmix.sample.filter.antlr4.query.Query;

import static com.github.devmix.sample.filter.antlr4.query.FilterFieldRule.eq;
import static com.github.devmix.sample.filter.antlr4.query.FilterFieldRule.ilike;
import static com.github.devmix.sample.filter.antlr4.query.FilterFieldRule.isNotNull;
import static com.github.devmix.sample.filter.antlr4.query.FilterLogicalRule.and;
import static com.github.devmix.sample.filter.antlr4.query.FilterLogicalRule.or;

/**
 * @author Sergey Grachev
 */
public class CompilerTest {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void main(final String[] args) throws JsonProcessingException {
        final var query1 = Query.builder().page(10).size(20)
                .filter(or(
                        isNotNull("_name"),
                        and(eq("_name", "maria"),
                                ilike("_name", "%ari%"),
                                eq("type", "local")),
                        and(eq("_name", "smith"),
                                eq("type", "oidc"))))
                .search("any text")
                .build();

        final var query2 = Query.builder().page(10).size(20)
                .filter(QueryFilterCompiler.compile("""
                                _name is not null
                                        or (_name = "maria" and _name ilike "%ari%" and type = "local")
                                        or (_name = "smith" and type = "oidc")
                        """))
                .search("any text")
                .build();

        System.out.println(query1.equals(query2));
        System.out.println(MAPPER.writeValueAsString(query1));
    }
}

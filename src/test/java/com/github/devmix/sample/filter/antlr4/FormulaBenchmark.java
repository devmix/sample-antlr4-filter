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
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.io.IOException;

/**
 * @author Sergey Grachev
 */
@State(Scope.Benchmark)
@Measurement(iterations = 1)
@Warmup(iterations = 1)
@Fork(value = 1, warmups = 1)
public class FormulaBenchmark {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private static final String JSON = """
            {
              "filter" : {
                "and" : [ {
                  "or" : [ {
                    "and" : [ {
                      "field" : "user.age",
                      "op" : "GTE",
                      "value" : 21
                    }, {
                      "field" : "status",
                      "op" : "EQ",
                      "value" : "active"
                    }, {
                      "field" : "user.disabled",
                      "op" : "EQ",
                      "value" : true
                    } ]
                  }, {
                    "field" : "role",
                    "op" : "ISN"
                  }, {
                    "field" : "role",
                    "op" : "EQ",
                    "value" : "admin"
                  }, {
                    "and" : [ {
                      "field" : "user.name",
                      "op" : "ISNN"
                    }, {
                      "field" : "user.name",
                      "op" : "LIKE"
                    } ]
                  } ]
                }, {
                  "field" : "user.id",
                  "op" : "IN",
                  "value" : [ "1", "2" ]
                }, {
                  "field" : "user.id",
                  "op" : "NIN",
                  "value" : [ "3", "4" ]
                }, {
                  "field" : "user.age",
                  "op" : "IN",
                  "value" : [ 20, 30, -40 ]
                }, {
                  "field" : "user.rate",
                  "op" : "IN",
                  "value" : [ 2.2, 3.3, -4.3 ]
                }, {
                  "field" : "user.active",
                  "op" : "EQ",
                  "value" : true
                } ]
              },
              "search" : "any text",
              "page" : 0,
              "size" : 10
            }
            """;

    private static final String QUERY = """
            (
                user.age gte 21 and status eq 'active' and user.disabled = true
            ) or (
                role is null or role = 'admin'
            ) or (
                user.name is not null and user.name like '%test%'
            ) and (
                user.id in ('1', '2') and user.id not in ('3', '4') and user.age in (20, +30, -40) and user.rate in (2.2, +3.3, -4.3)
            ) and (
                user.active = true
            )
            """;

    @Setup(Level.Invocation)
    public void setUp() throws IOException {

    }

    @Benchmark
    @BenchmarkMode(Mode.Throughput)
    public void benchJson() throws JsonProcessingException {
        MAPPER.readValue(JSON, Query.class);
    }

    @Benchmark
    @BenchmarkMode(Mode.Throughput)
    public void benchQuery() {
        QueryFilterCompiler.compile(QUERY);
    }

}

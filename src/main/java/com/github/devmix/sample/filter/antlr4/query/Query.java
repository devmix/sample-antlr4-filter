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

package com.github.devmix.sample.filter.antlr4.query;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.github.devmix.sample.filter.antlr4.json.FilterDeserializer;
import com.github.devmix.sample.filter.antlr4.json.FilterSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.annotation.Nullable;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a query for filtering and searching data.
 *
 * @author Sergey Grachev
 */
@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor
public final class Query implements Serializable {

    @Serial
    private static final long serialVersionUID = -7649292546603153860L;

    /**
     * The filter rule used to define the filtering criteria for the query.
     */
    @JsonDeserialize(using = FilterDeserializer.class)
    @JsonSerialize(using = FilterSerializer.class)
    @JsonProperty("filter")
    private @Nullable FilterRule filter;

    /**
     * The search term used to define the global search criteria for the query.
     */
    @JsonProperty("search")
    private @Nullable String search;

    /**
     * The page number for pagination of results.
     */
    @JsonProperty("page")
    private int page = 0;

    /**
     * The size of the result set to return.
     */
    @JsonProperty("size")
    private int size = 20;

    @Override
    public boolean equals(final Object object) {
        if (!(object instanceof final Query query)) return false;
        return page == query.page
                && size == query.size
                && Objects.equals(filter, query.filter)
                && Objects.equals(search, query.search);
    }

    @Override
    public int hashCode() {
        return Objects.hash(filter, search, page, size);
    }
}

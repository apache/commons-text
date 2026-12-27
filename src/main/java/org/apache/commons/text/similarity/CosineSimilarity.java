/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.commons.text.similarity;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Measures the Cosine similarity of two vectors of an inner product space and compares the angle between them.
 * <p>
 * For further explanation about the Cosine Similarity, refer to https://en.wikipedia.org/wiki/Cosine_similarity.
 * </p>
 * <p>
 * Instances of this class are immutable and are safe for use by multiple concurrent threads.
 * </p>
 *
 * @since 1.0
 */
public class CosineSimilarity {

    /**
     * The singleton instance.
     */
    static final CosineSimilarity INSTANCE = new CosineSimilarity();

    /**
     * Construct a new instance.
     */
    public CosineSimilarity() {
        // empty
    }

    /**
     * Calculates the cosine similarity for two given vectors.
     *
     * @param leftVector left vector.
     * @param rightVector right vector.
     * @return cosine similarity between the two vectors.
     */
    public Double cosineSimilarity(final Map<CharSequence, Integer> leftVector, final Map<CharSequence, Integer> rightVector) {
        if (leftVector == null || rightVector == null) {
            throw new IllegalArgumentException("Vectors must not be null");
        }
        final Set<CharSequence> intersection = getIntersection(leftVector, rightVector);
        final double dotProduct = dot(leftVector, rightVector, intersection);
        final double d1 = dot(leftVector, leftVector, leftVector.keySet());
        final double d2 = dot(rightVector, rightVector, rightVector.keySet());
        final double cosineSimilarity;
        if (d1 <= 0.0 || d2 <= 0.0) {
            cosineSimilarity = 0.0;
        } else {
            // A single sqrt is exact for identical or opposite vectors; the clamp absorbs remaining rounding error.
            cosineSimilarity = Math.max(-1.0, Math.min(1.0, dotProduct / Math.sqrt(d1 * d2)));
        }
        return cosineSimilarity;
    }

    /**
     * Computes the dot product of two vectors. It ignores remaining elements. It means
     * that if a vector is longer than other, then a smaller part of it will be used to compute
     * the dot product. The sum is exact and rounded only once, on conversion to {@code double}.
     *
     * @param leftVector left vector.
     * @param rightVector right vector.
     * @param intersection common elements.
     * @return The dot product.
     */
    private double dot(final Map<CharSequence, Integer> leftVector, final Map<CharSequence, Integer> rightVector, final Set<CharSequence> intersection) {
        BigInteger dotProduct = BigInteger.ZERO;
        for (final CharSequence key : intersection) {
            dotProduct = dotProduct.add(BigInteger.valueOf(leftVector.get(key) * (long) rightVector.get(key)));
        }
        return dotProduct.doubleValue();
    }

    /**
     * Returns a set with keys common to the two given maps.
     *
     * @param leftVector left vector map.
     * @param rightVector right vector map.
     * @return common strings.
     */
    private Set<CharSequence> getIntersection(final Map<CharSequence, Integer> leftVector, final Map<CharSequence, Integer> rightVector) {
        final Set<CharSequence> intersection = new HashSet<>(leftVector.keySet());
        intersection.retainAll(rightVector.keySet());
        return intersection;
    }
}

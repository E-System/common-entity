/*
 * Copyright 2016 E-System LLC
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package com.es.lib.entity.condition

import spock.lang.Specification

/**
 * @author Zuzoev Dmitry - zuzoev.d@ext-system.com
 * @since 31.05.14
 */
class ConditionBuilderSpec extends Specification {

    def "Expect exp1 after construction"() {
        expect:
        " exp1" == cb
        where:
        cb = new Conditions().add().first("exp1").end().statement
    }

    def "Expect (and exp1 and exp2)"() {
        expect:
        " and exp1 and exp2" == cb
        where:
        cb = new Conditions().add().first("and exp1").add().first("and exp2").end().statement
    }

    def "Expect second statement and parameters when firstActive is false"() {
        given:
        def conditions = new Conditions()
        def builder = conditions.add(false)
        builder.first("and 1=1").second("and 2=2").param("p2", 200).param("p3", 300)

        expect:
        !conditions.isEmpty()
        conditions.getStatement() == " and 2=2"
        conditions.getParameters() == [p2: 200, p3: 300]
        conditions.toString().contains("Conditions [items=")
    }

    def "ParamsBuilder chaining and methods"() {
        given:
        def conditions = new Conditions()
        def pb = conditions.add().first("a = :a").param("a", 1)
        pb.second("b = :b")
        pb.add(true).first("c = :c").param("c", 3)
        pb.add().first("d = :d")

        expect:
        conditions.getStatement() == " a = :a c = :c d = :d"
        conditions.getParameters() == [a: 1, c: 3]
        pb.internalBuild() != null
        pb.end().is(conditions)
    }

    def "Empty conditions"() {
        given:
        def conditions = new Conditions()

        expect:
        conditions.isEmpty()
        conditions.getStatement() == ""
        conditions.getParameters().isEmpty()
    }

    def "Direct Condition and Statement instantiation"() {
        given:
        def st1 = new Statement("a = 1", [a: 1])
        def st2 = new Statement("b = 2", [b: 2])
        def cond1 = new Condition(st1)
        def cond2 = new Condition(false, st1, st2)

        expect:
        cond1.getStatement() == st1
        cond2.getStatement() == st2
        cond1.toString().contains("firstActive=true")
        st1.toString().contains("equation=a = 1")
    }
}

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

package com.es.lib.entity.condition.v2

import spock.lang.Specification

class QConditionsSpec extends Specification {

    def "Empty conditions"() {
        given:
        def conditions = new QConditions()

        expect:
        conditions.isEmpty()
        !conditions.isBreakSelect()
        conditions.getStatement() == ""
        conditions.getParameters().isEmpty()
    }

    def "Add conditions and evaluate statement"() {
        given:
        def conditions = new QConditions(
                QC.always(QC.stmt("and a = :id", QC.param("id", { 1 })))
        )

        when:
        conditions.add(
                QC.ifTrue({ true }, QC.stmt("and b = :bVal", QC.param("bVal", { "test" })), QC.stmt()),
                QC.ifTrue({ false }, QC.stmt("and c = :cVal", QC.param("cVal", { 123 })), QC.stmt("and fallback = 1"))
        )

        then:
        !conditions.isEmpty()
        !conditions.isBreakSelect()
        conditions.getStatement() == " and a = :id and b = :bVal and fallback = 1"
        conditions.getParameters() == [id: 1, bVal: "test"]
    }

    def "BreakSelect when empty statement is encountered"() {
        given:
        def conditions = new QConditions(
                QC.always(QC.stmt("and a = 1")),
                QC.always(QC.stmt())
        )

        expect:
        conditions.isBreakSelect()
    }

    def "QStatement methods and static generator"() {
        given:
        def param = new QParam("key", { "val" })
        def stmt = new QStatement("a = :key", param)

        expect:
        stmt.expression == "a = :key"
        !stmt.isEmpty()
        !stmt.isEmptyParams()
        stmt.params.size() == 1
        stmt.params.first().name == "key"
        stmt.params.first().value.get() == "val"
        stmt.toString().contains("expression='a = :key'")
        param.toString().contains("name='key'")

        when:
        def emptyParamsStmt = new QStatement("empty")
        then:
        emptyParamsStmt.isEmptyParams()

        when:
        def generated1 = QStatement.generate()
        def generated2 = QStatement.generate(new QConditions())

        then:
        generated1.conditions.size() == 2
        generated2.conditions.size() == 2
        generated1.getStatement().trim() == "and a = :id"
        generated1.getParameters() == [id: 1]
    }

    def "QCondition coverage"() {
        given:
        def c1 = new QCondition(QC.stmt("first"))
        def c2 = new QCondition({ true }, QC.stmt("first"), QC.stmt("second"))
        def c3 = new QCondition({ false }, QC.stmt("first"), QC.stmt("second"))

        expect:
        c1.getStatement().is(c1.first)
        c2.getStatement().is(c2.first)
        c3.getStatement().is(c3.second)
        c2.toString().contains("first=")
        c2.decisionFunction != null
    }

    def "IQStatement and QStatementEmpty"() {
        given:
        def empty = new QStatementEmpty()
        def iq = new IQStatement(false)

        expect:
        empty.isEmpty()
        !iq.isEmpty()
        QC.STATEMENT_EMPTY.isEmpty()
    }
}

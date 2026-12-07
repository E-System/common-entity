/*
 * Copyright (c) E-System - All Rights Reserved
 * Unauthorized copying of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 *
 * Written by E-System team (https://ext-system.com), 2016
 */

package com.es.lib.entity.iface.security.model

import com.es.lib.entity.iface.security.code.GroupSelectAction
import com.es.lib.entity.iface.security.code.ISecurityAction
import spock.lang.Specification

class PermissionListBuilderSpec extends Specification {

    def "Build permissions, remove and verify"() {
        given:
        def builder = new PermissionListBuilder()

        when:
        builder.add("admin", "users", ISecurityAction.VIEW, ISecurityAction.EDIT, ISecurityAction.DELETE)
        builder.add("admin", "roles", ISecurityAction.VIEW)
        builder.add("user", "profile", ISecurityAction.VIEW, ISecurityAction.EDIT)
        builder.add("toRemoveGroup", "dummy", "action")
        builder.add("user", "toRemoveTarget", "action")

        builder.remove("toRemoveGroup")
        builder.remove("user", "toRemoveTarget")
        builder.remove("admin", "users", ISecurityAction.DELETE)

        def groups = builder.build()

        then:
        builder.toString().contains("items=")
        groups.size() == 2
        groups.findByCode("admin") != null
        groups.findByCode("user") != null
        groups.findByCode("unknown") == null

        def adminGroup = groups.findByCode("admin")
        adminGroup.code == "admin"
        adminGroup.targets.size() == 2
        adminGroup.toString().contains("admin")
        def usersTarget = adminGroup.targets.find { it.code == "users" }
        usersTarget.actions == [ISecurityAction.VIEW, ISecurityAction.EDIT] as Set
        usersTarget.toString().contains("users")

        def actions = groups.getActions()
        actions.containsKey("users")
        actions["users"].contains(ISecurityAction.VIEW)
        actions["users"].contains(ISecurityAction.EDIT)
        !actions["users"].contains(ISecurityAction.DELETE)

        def groupedActions = groups.getGroupedActions()
        groupedActions.containsKey("admin")
        groupedActions.containsKey("user")

        def keys = groups.getKeys()
        keys.contains(ISecurityAction.join("users", ISecurityAction.VIEW))
        keys.contains(ISecurityAction.join("users", ISecurityAction.EDIT))
        keys.contains(ISecurityAction.join("roles", ISecurityAction.VIEW))
        keys.contains(ISecurityAction.join("profile", ISecurityAction.VIEW))
        keys.contains(ISecurityAction.join("profile", ISecurityAction.EDIT))
        !keys.contains(ISecurityAction.join("users", ISecurityAction.DELETE))
    }

    def "Groups constructors and isAnyTargetAvailable"() {
        given:
        def emptyGroups = new Groups()
        def capacityGroups = new Groups(10)

        expect:
        !emptyGroups.isAnyTargetAvailable()
        emptyGroups.filter(null).isEmpty()
        emptyGroups.filter([]).isEmpty()

        when:
        def g1 = new Group("g1", [new Target("t1", ["a1"])])
        def g2 = new Group("g2", [])
        def groups = new Groups([g1, g2])

        then:
        groups.size() == 2
        groups.isAnyTargetAvailable()
        groups.findByCode("g1").is(g1)
        groups.findByCode("g2").is(g2)
    }

    def "Groups filter by available keys"() {
        given:
        def builder = new PermissionListBuilder()
        builder.add("admin", "users", ISecurityAction.VIEW, ISecurityAction.EDIT)
        builder.add("user", "profile", ISecurityAction.VIEW)
        def groups = builder.build()

        when:
        def filtered = groups.filter([ISecurityAction.join("users", ISecurityAction.VIEW)])

        then:
        filtered.size() == 1
        filtered.findByCode("admin") != null
        filtered.findByCode("admin").targets.size() == 1
        filtered.findByCode("admin").targets.first().actions == [ISecurityAction.VIEW]
        filtered.findByCode("user") == null
    }

    def "GroupSelectAction selections"() {
        given:
        def targets = ["users", "roles"]
        Map<String, Collection<String>> actions = [
                users: [ISecurityAction.VIEW, ISecurityAction.EDIT, ISecurityAction.DELETE],
                roles: [ISecurityAction.VIEW, ISecurityAction.EDIT]
        ]
        Map<String, String[]> selection = [
                users: [] as String[],
                roles: [] as String[]
        ]

        when: "SET_VIEW_ALL"
        GroupSelectAction.selectGroup(GroupSelectAction.SET_VIEW_ALL, targets, actions, selection)
        then:
        selection["users"] as Set == [ISecurityAction.join("users", ISecurityAction.VIEW)] as Set
        selection["roles"] as Set == [ISecurityAction.join("roles", ISecurityAction.VIEW)] as Set

        when: "SET_EDIT_ALL"
        GroupSelectAction.selectGroup(GroupSelectAction.SET_EDIT_ALL, targets, actions, selection)
        then:
        selection["users"] as Set == [ISecurityAction.join("users", ISecurityAction.VIEW), ISecurityAction.join("users", ISecurityAction.EDIT)] as Set
        selection["roles"] as Set == [ISecurityAction.join("roles", ISecurityAction.VIEW), ISecurityAction.join("roles", ISecurityAction.EDIT)] as Set

        when: "SET_DELETE_ALL"
        GroupSelectAction.selectGroup(GroupSelectAction.SET_DELETE_ALL, targets, actions, selection)
        then:
        selection["users"].contains(ISecurityAction.join("users", ISecurityAction.DELETE))
        !selection["roles"].contains(ISecurityAction.join("roles", ISecurityAction.DELETE))

        when: "CLEAR_DELETE_ALL"
        GroupSelectAction.selectGroup(GroupSelectAction.CLEAR_DELETE_ALL, targets, actions, selection)
        then:
        !selection["users"].contains(ISecurityAction.join("users", ISecurityAction.DELETE))

        when: "CLEAR_EDIT_ALL"
        GroupSelectAction.selectGroup(GroupSelectAction.CLEAR_EDIT_ALL, targets, actions, selection)
        then:
        !selection["users"].contains(ISecurityAction.join("users", ISecurityAction.EDIT))
        !selection["roles"].contains(ISecurityAction.join("roles", ISecurityAction.EDIT))

        when: "CLEAR_VIEW_ALL"
        GroupSelectAction.selectGroup(GroupSelectAction.CLEAR_VIEW_ALL, targets, actions, selection)
        then:
        selection["users"].length == 0
        selection["roles"].length == 0

        when: "SET_ALL"
        GroupSelectAction.selectGroup(GroupSelectAction.SET_ALL, targets, actions, selection)
        then:
        selection["users"].length == 3
        selection["roles"].length == 2

        when: "CLEAR_ALL"
        GroupSelectAction.selectGroup(GroupSelectAction.CLEAR_ALL, targets, actions, selection)
        then:
        selection["users"].length == 0
        selection["roles"].length == 0

        when: "Empty targets"
        GroupSelectAction.selectGroup(GroupSelectAction.SET_ALL, [], actions, selection)
        then:
        noExceptionThrown()
    }
}

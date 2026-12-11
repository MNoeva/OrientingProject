package com.orienting.menu;

import com.orienting.command.Action;
import com.orienting.common.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class MenuEntry {
    private String name;
    private Action action;
    private List<UserRole> accessRoles;

}

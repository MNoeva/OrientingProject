package com.orienting.controller;

import com.orienting.command.Command;
import com.orienting.command.CommandWithInputs;
import com.orienting.common.dto.AuthenticationResponseDto;
import com.orienting.common.dto.LoginRequestDto;
import com.orienting.common.dto.UserCreationDto;
import com.orienting.common.dto.UserDto;
import com.orienting.common.enums.UserRole;
import com.orienting.context.UserContext;
import com.orienting.menu.Menu;
import com.orienting.menu.MenuEntry;
import com.orienting.utils.Arguments;
import com.orienting.utils.Messages;

import java.util.List;
import java.util.Map;

import static com.orienting.menu.MenuSwitch.showMenu;

public class AuthenticationController extends OrientingMainController {
    public AuthenticationController(Map<String, Menu> menus, String hostAndPort) {
        super(menus, hostAndPort, Messages.REST_API_AUTHENTICATION_ENDPOINT);
    }

    public void addLoginMenu() {
        Menu loginMenu = new Menu(Messages.LOGIN_MENU, List.of(login(), goToMain()));
        menus.put(Messages.LOGIN_MENU, loginMenu);
    }

    public void addRegisterMenu() {
        Menu registerMenu = new Menu(Messages.REGISTER_MENU, List.of(register(), goToMain()));
        menus.put(Messages.REGISTER_MENU, registerMenu);
    }

    public void addLoggedInUserMenu() {
        MenuEntry menuUsers = new MenuEntry(Messages.MENU_USERS_ENTRY, new Command(() -> showMenu(Messages.MANAGE_USERS_MENU)), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));
        MenuEntry menuClubs = new MenuEntry(Messages.MENU_CLUBS_ENTRY, new Command(() -> showMenu(Messages.MANAGE_CLUBS_MENU)), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));
        MenuEntry menuCompetitions = new MenuEntry(Messages.MENU_COMPETITIONS_ENTRY, new Command(() -> showMenu(Messages.MANAGE_COMPETITIONS_MENU)), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));

        Menu loggedInUser = new Menu(Messages.LOGGED_IN_USER_MENU, List.of(menuUsers, menuClubs, menuCompetitions, logout()));
        menus.put(Messages.LOGGED_IN_USER_MENU, loggedInUser);
    }

    public MenuEntry login() {
        return new MenuEntry(Messages.SIGN_IN_ENTRY, new CommandWithInputs(List.of(Arguments.email, Arguments.password), (args) -> {
            LoginRequestDto user = new LoginRequestDto(args.get(0).getValue(), args.get(1).getValue());
            AuthenticationResponseDto authResponse = (AuthenticationResponseDto) makeRequest(user, url + Messages.LOGIN_CRITERIA, Messages.POST_METHOD, new AuthenticationResponseDto());
            if (authResponse != null) {
                System.out.println(Messages.SUCCESSFULLY_LOGIN);
                UserContext.setToken(authResponse.getAccessToken());
                UserContext.setRefreshToken(authResponse.getRefreshToken());
                UserContext.setRole(authResponse.getRole());
                UserContext.setEmail(user.getEmail());
                showMenu(Messages.LOGGED_IN_USER_MENU);
            } else {
                showMenu(Messages.LOGIN_MENU);
            }
        }), null);
    }

    public MenuEntry register() {
        return new MenuEntry(Messages.SIGN_UP_ENTRY, new CommandWithInputs(List.of(Arguments.email, Arguments.password, Arguments.firstName, Arguments.lastName, Arguments.ucn, Arguments.phoneNumber, Arguments.group, Arguments.role, Arguments.clubId), (args) -> {
            UserCreationDto user = new UserCreationDto(args.get(0).getValue(), args.get(1).getValue(), args.get(2).getValue(), args.get(3).getValue(), args.get(4).getValue(), args.get(5).getValue(), args.get(6).getValue(), args.get(7).getValue(), args.get(8).getValue());
            UserDto authResponse = (UserDto) makeRequest(user, url + Messages.REGISTER_CRITERIA, Messages.POST_METHOD, new UserDto());
            if (authResponse != null) {
                System.out.println(Messages.SUCCESSFULLY_REGISTRATION_ENTRY);
                showMenu(Messages.LOGIN_MENU);
            } else {
                showMenu(Messages.REGISTER_MENU);
            }
        }), null);
    }

    public AuthenticationResponseDto refreshToken() {
        return (AuthenticationResponseDto) makeRequest(UserContext.getRefreshToken(), url + Messages.REFRESH_CRITERIA, Messages.POST_METHOD, new AuthenticationResponseDto());
    }

    protected MenuEntry logout() {
        return new MenuEntry(Messages.LOGOUT_ENTRY, new Command(() -> {
            makeRequest(UserContext.getRefreshToken(), url + Messages.LOGOUT_CRITERIA, Messages.POST_METHOD, null);
            UserContext.restart();
            showMenu(Messages.MAIN_MENU);
        }), List.of(UserRole.COACH, UserRole.ADMIN, UserRole.COMPETITOR));
    }
}

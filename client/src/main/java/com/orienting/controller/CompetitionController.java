package com.orienting.controller;

import com.orienting.command.CommandWithInputs;
import com.orienting.common.dto.*;
import com.orienting.common.enums.UserRole;
import com.orienting.menu.Menu;
import com.orienting.menu.MenuEntry;
import com.orienting.utils.Arguments;
import com.orienting.utils.Messages;
import com.orienting.utils.JsonFormatter;
import org.modelmapper.internal.Pair;

import java.text.MessageFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.orienting.menu.MenuSwitch.showMenu;

public class CompetitionController extends OrientingMainController {
    public CompetitionController(Map<String, Menu> menus, String hostAndPort) {
        super(menus, hostAndPort, Messages.REST_API_COMPETITIONS_ENDPOINT);
    }

    public void addCompetitionMenu(AuthenticationController authenticationController) {
        Menu competitionMenu = new Menu(Messages.MANAGE_COMPETITIONS_MENU,
                List.of(getAllCompetitionsWithParticipants(), getCompetitionByDate(), getCompetitionById(), getCompetitionByIdWithParticipants(), createCompetition(), deleteCompetitionById(), updateCompetitionByCompIdPatch(), updateCompetitionByCompIdPut(),
                        uploadFilesToCompetition(), downloadCompetitionFiles(),
                        requestParticipationById(), requestParticipationByName(), requestLoggedInUserParticipationById(), requestLoggedInUserParticipationByName(), removeParticipationById(), removeParticipationByName(), removeLoggedInUserParticipationById(), removeLoggedInUserParticipationByName(), backToThePreviousMenu(), authenticationController.logout()));
        menus.put(Messages.MANAGE_COMPETITIONS_MENU, competitionMenu);
    }

    public MenuEntry getAllCompetitions() {
        return new MenuEntry(Messages.GET_ALL_COMPETITIONS_ENTRY, new CommandWithInputs(List.of(Arguments.pageNumber, Arguments.pageSize), (args) -> {
            Pair<Integer, Integer> page = validatePaginationFields(args.get(0).getValue(), args.get(1).getValue());
            String endpoint = MessageFormat.format(Messages.PAGINATION_ENDPOINT, page.getLeft(), page.getRight());
            PaginationPairDto<CompetitionDto> result = (PaginationPairDto<CompetitionDto>) makeRequest(null, url + endpoint, Messages.GET_METHOD, new PaginationPairDto<>());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MAIN_MENU);
        }), null);
    }

    private MenuEntry getAllCompetitionsWithParticipants() {
        return new MenuEntry(Messages.GET_ALL_COMPETITIONS_WITH_PARTICIPANTS_ENTRY, new CommandWithInputs(List.of(Arguments.pageNumber, Arguments.pageSize), (args) -> {
            Pair<Integer, Integer> page = validatePaginationFields(args.get(0).getValue(), args.get(1).getValue());
            String endpoint = MessageFormat.format(Messages.PAGINATION_ENDPOINT, page.getLeft(), page.getRight());
            PaginationPairDto<CompetitionDto> result = (PaginationPairDto<CompetitionDto>) makeRequest(null, url + Messages.ALL_COMPETITIONS_WITH_PARTICIPANTS_CRITERIA + endpoint, Messages.GET_METHOD, new PaginationPairDto<>());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));
    }

    private MenuEntry getCompetitionByDate() {
        return new MenuEntry(Messages.GET_COMPETITION_BY_DATE_ENTRY, new CommandWithInputs(List.of(Arguments.date), (args) -> {
            if (isValidDate(args.getFirst().getValue())) {
                List<CompetitionDto> result = (List<CompetitionDto>) makeRequest(null, url + Messages.DATE_CRITERIA + args.getFirst().getValue(), Messages.GET_METHOD, new ArrayList<CompetitionDto>());
                if (result != null)
                    System.out.println(JsonFormatter.formatJson(result));
            } else System.err.println(Messages.INVALID_DATE);
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));
    }

    private MenuEntry getCompetitionById() {
        return new MenuEntry(Messages.GET_COMPETITION_BY_ID_ENTRY, new CommandWithInputs(List.of(Arguments.compId), (args) -> {
            CompetitionDto result = (CompetitionDto) makeRequest(null, url + Messages.SLASH + validateId(args.getFirst().getValue()), Messages.GET_METHOD, new CompetitionDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));
    }

    private MenuEntry getCompetitionByIdWithParticipants() {
        return new MenuEntry(Messages.GET_COMPETITION_BY_ID_WITH_PARTICIPANTS_ENTRY, new CommandWithInputs(List.of(Arguments.compId), (args) -> {
            CompetitionDto result = (CompetitionDto) makeRequest(null, url + Messages.WITH_USERS_BY_COMPETITION_ID_CRITERIA + validateId(args.getFirst().getValue()), Messages.GET_METHOD, new CompetitionDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));
    }

    private MenuEntry createCompetition() {
        return new MenuEntry(Messages.CREATE_COMPETITION_ENTRY, new CommandWithInputs(List.of(Arguments.competitionName, Arguments.date, Arguments.time, Arguments.deadline, Arguments.location, Arguments.coordinates, Arguments.filePaths), (args) -> {
            CompetitionCreateAndUpdateDto competition = new CompetitionCreateAndUpdateDto(args.get(0).getValue(), args.get(1).getValue(), args.get(2).getValue(), args.get(3).getValue(), args.get(4).getValue(), args.get(5).getValue());
            List<String> files = parseFilePaths(args.get(6).getValue());
            CompetitionDto result = (CompetitionDto) makeMultipartRequest(competition, Messages.COMPETITION_PART, Messages.FILES_PART, files, url, Messages.POST_METHOD, new CompetitionDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry deleteCompetitionById() {
        return new MenuEntry(Messages.DELETE_COMPETITION_ENTRY, new CommandWithInputs(List.of(Arguments.compId), (args) -> {
            CompetitionDto result = (CompetitionDto) makeRequest(null, url + Messages.SLASH + validateId(args.getFirst().getValue()), "DELETE", new CompetitionDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry updateCompetitionByCompIdPatch() {
        return new MenuEntry(Messages.UPDATE_COMPETITION_PATCH_ENTRY, new CommandWithInputs(List.of(Arguments.compId, Arguments.competitionName, Arguments.date, Arguments.time, Arguments.deadline, Arguments.location, Arguments.coordinates, Arguments.filePaths), (args) -> {
            CompetitionCreateAndUpdateDto competition = new CompetitionCreateAndUpdateDto(args.get(1).getValue(), args.get(2).getValue(), args.get(3).getValue(), args.get(4).getValue(), args.get(5).getValue(), args.get(6).getValue());
            List<String> files = parseFilePaths(args.get(7).getValue());
            CompetitionDto result = (CompetitionDto) makeMultipartRequest(competition, Messages.COMPETITION_PART, Messages.FILES_PART, files, url + Messages.SLASH + validateId(args.get(0).getValue()), Messages.PATCH_METHOD, new CompetitionDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry updateCompetitionByCompIdPut() {
        return new MenuEntry(Messages.UPDATE_COMPETITION_PUT_ENTRY, new CommandWithInputs(List.of(Arguments.compId, Arguments.competitionName, Arguments.date, Arguments.time, Arguments.deadline, Arguments.location, Arguments.coordinates, Arguments.filePaths), (args) -> {
            CompetitionCreateAndUpdateDto competition = new CompetitionCreateAndUpdateDto(args.get(1).getValue(), args.get(2).getValue(), args.get(3).getValue(), args.get(4).getValue(), args.get(5).getValue(), args.get(6).getValue());
            List<String> files = parseFilePaths(args.get(7).getValue());
            CompetitionDto result = (CompetitionDto) makeMultipartRequest(competition, Messages.COMPETITION_PART, Messages.FILES_PART, files, url + Messages.SLASH + validateId(args.get(0).getValue()), Messages.PUT_METHOD, new CompetitionDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry uploadFilesToCompetition() {
        return new MenuEntry(Messages.UPLOAD_COMPETITION_FILES_ENTRY, new CommandWithInputs(List.of(Arguments.compId, Arguments.requiredFilePaths), (args) -> {
            List<String> files = parseFilePaths(args.get(1).getValue());
            if (files.isEmpty()) {
                System.err.println(Messages.NO_FILES_PROVIDED);
                showMenu(Messages.MANAGE_COMPETITIONS_MENU);
                return;
            }
            String result = (String) makeMultipartRequest(null, Messages.COMPETITION_PART, Messages.FILES_PART, files, url + Messages.SLASH + validateId(args.get(0).getValue()), Messages.POST_METHOD, Messages.EMPTY_STRING);
            if (result != null)
                System.out.println(result);
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry downloadCompetitionFiles() {
        return new MenuEntry(Messages.DOWNLOAD_COMPETITION_FILES_ENTRY, new CommandWithInputs(List.of(Arguments.compId, Arguments.downloadTarget), (args) -> {
            downloadToFile(url + Messages.SLASH + validateId(args.get(0).getValue()) + Messages.DOWNLOAD_FILES_CRITERIA, args.get(1).getValue());
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));
    }

    private MenuEntry requestParticipationById() {
        return new MenuEntry(Messages.REQUEST_PARTICIPATION_OF_USER_BY_ID_ENTRY, new CommandWithInputs(List.of(Arguments.userId, Arguments.compId), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.REQUEST_BY_ID_CRITERIA + validateId(args.get(0).getValue()) + Messages.SLASH + validateId(args.get(1).getValue()), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH));
    }

    private MenuEntry requestParticipationByName() {
        return new MenuEntry(Messages.REQUEST_PARTICIPATION_OF_USER_BY_NAME_ENTRY, new CommandWithInputs(List.of(Arguments.userId, Arguments.competitionName), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.REQUEST_BY_NAME_CRITERIA + validateId(args.get(0).getValue()) + Messages.SLASH + validateId(args.get(1).getValue()), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH));
    }

    private MenuEntry requestLoggedInUserParticipationById() {
        return new MenuEntry(Messages.REQUEST_PARTICIPATION_ME_BY_ID_ENTRY, new CommandWithInputs(List.of(Arguments.compId), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.REQUEST_BY_ID_CRITERIA + validateId(args.getFirst().getValue()), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.COMPETITOR, UserRole.COACH));
    }

    private MenuEntry requestLoggedInUserParticipationByName() {
        return new MenuEntry(Messages.REQUEST_PARTICIPATION_ME_BY_NAME_ENTRY, new CommandWithInputs(List.of(Arguments.competitionName), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.REQUEST_BY_NAME_CRITERIA + args.get(0).getValue(), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.COMPETITOR, UserRole.COACH));
    }

    private MenuEntry removeParticipationById() {
        return new MenuEntry(Messages.REMOVE_PARTICIPATION_OF_USER_BY_ID_ENTRY, new CommandWithInputs(List.of(Arguments.userId, Arguments.compId), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.REMOVE_BY_ID_CRITERIA + validateId(args.get(0).getValue()) + Messages.SLASH + validateId(args.get(1).getValue()), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH));
    }

    private MenuEntry removeParticipationByName() {
        return new MenuEntry(Messages.REMOVE_PARTICIPATION_OF_USER_BY_NAME_ENTRY, new CommandWithInputs(List.of(Arguments.userId, Arguments.competitionName), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.REMOVE_BY_NAME_CRITERIA + validateId(args.get(0).getValue()) + Messages.SLASH + args.get(1).getValue(), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH));
    }

    private MenuEntry removeLoggedInUserParticipationById() {
        return new MenuEntry(Messages.REMOVE_PARTICIPATION_ME_BY_ID_ENTRY, new CommandWithInputs(List.of(Arguments.compId), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.REMOVE_BY_ID_CRITERIA + validateId(args.getFirst().getValue()), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.COMPETITOR, UserRole.COACH));
    }

    private MenuEntry removeLoggedInUserParticipationByName() {
        return new MenuEntry(Messages.REMOVE_PARTICIPATION_ME_BY_NAME_ENTRY, new CommandWithInputs(List.of(Arguments.competitionName), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.REMOVE_BY_NAME_CRITERIA + args.getFirst().getValue(), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_COMPETITIONS_MENU);
        }), List.of(UserRole.COMPETITOR, UserRole.COACH));
    }

    private static boolean isValidDate(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(Messages.DATE_PATTERN_MATCH);
            sdf.setLenient(false);
            sdf.parse(dateStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

}

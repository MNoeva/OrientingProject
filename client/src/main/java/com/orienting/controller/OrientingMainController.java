package com.orienting.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.orienting.command.Command;
import com.orienting.common.dto.AuthenticationResponseDto;
import com.orienting.common.enums.UserRole;
import com.orienting.context.UserContext;
import com.orienting.menu.Menu;
import com.orienting.menu.MenuEntry;
import com.orienting.utils.Messages;
import org.modelmapper.internal.Pair;

import java.net.HttpURLConnection;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import static com.orienting.menu.MenuSwitch.showMenu;

public class OrientingMainController {
    protected Map<String, Menu> menus;
    protected String url;

    public OrientingMainController(Map<String, Menu> menus, String hostAndPort, String requestMap) {
        this.menus = menus;
        this.url = hostAndPort.concat(requestMap);
    }

    protected Object makeRequest(Object object, String url, String httpMethod, Object responseType) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String requestBody = null;
            if (httpMethod.equals(Messages.POST_METHOD) || httpMethod.equals(Messages.PUT_METHOD) || httpMethod.equals(Messages.PATCH_METHOD)) {
                requestBody = objectMapper.writeValueAsString(object);
            }
            HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header(Messages.ACCEPT_HEADER, Messages.APPLICATION_JSON)
                    .header(Messages.AUTHORIZATION_HEADER, Messages.BEARER + UserContext.getToken());
            if (requestBody != null) {
                requestBuilder.header(Messages.CONTENT_TYPE_HEADER, Messages.APPLICATION_JSON);
            }
            HttpRequest.BodyPublisher bodyPublisher = requestBody != null ? HttpRequest.BodyPublishers.ofString(requestBody) : HttpRequest.BodyPublishers.noBody();
            requestBuilder.method(httpMethod, bodyPublisher);
            HttpRequest request = requestBuilder.build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int responseCode = response.statusCode();
            if (responseCode == HttpURLConnection.HTTP_OK
                    || responseCode == HttpURLConnection.HTTP_CREATED
                    || responseCode == HttpURLConnection.HTTP_ACCEPTED
                    || responseCode == HttpURLConnection.HTTP_NO_CONTENT) {
                if (responseCode == HttpURLConnection.HTTP_NO_CONTENT || response.body().isBlank() || responseType == null) {
                    return null;
                }
                return objectMapper.readValue(response.body(), responseType.getClass());
            } else if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
                AuthenticationController authenticationController = new AuthenticationController(menus, url);
                AuthenticationResponseDto authResponse = authenticationController.refresh(UserContext.getRefreshToken());
                if (authResponse != null) {
                    UserContext.setToken(authResponse.getAccessToken());
                    UserContext.setRefreshToken(authResponse.getRefreshToken());
                    return makeRequest(object, url, httpMethod, responseType);
                }
            } else {
                System.out.println(Messages.HTTP_ERROR + responseCode);
                System.out.println(Messages.HTTP_RESPONSE + response.body());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

//    private HttpEntity buildMultipartForm(CompetitionClientDto competition) throws IOException {
//        ObjectMapper objectMapper = new ObjectMapper();
//        objectMapper.findAndRegisterModules();
//        MultipartEntityBuilder builder = MultipartEntityBuilder.create();
//        builder.addPart(
//                "competition",
//                new StringBody(objectMapper.writeValueAsString(competition), ContentType.APPLICATION_JSON)
//        );
//        if (competition.getFilePaths() != null) {
//            for (String filePath : competition.getFilePaths()) {
//                File file = new File(filePath);
//                if (!file.exists() || !file.isFile()) {
//                    throw new FileNotFoundException("File not found: " + filePath);
//                }
//                String contentType = Files.probeContentType(file.toPath());
//                builder.addBinaryBody(
//                        "files",
//                        file,
//                        ContentType.parse(contentType != null ? contentType : "application/octet-stream"),
//                        file.getName()
//                );
//            }
//        }
//        return builder.build();
//    }

    protected static Integer validateId(String id) {
        if (id.matches(Messages.DIGIT_MATCH)) {
            return Integer.parseInt(id);
        } else if (id.matches(Messages.EMPTY_STRING)) {
            return null;
        } else {
            return -1;
        }
    }

    protected static Pair<Integer, Integer> validatePaginationFields(String pageNumber, String pageSize) {
        Integer pageNumberInt = validatePaginationFields(pageNumber);
        Integer pageSizeInt = validatePaginationFields(pageSize);
        return getPaginationDefaults(pageNumberInt, pageSizeInt);
    }

    private static Integer validatePaginationFields(String id) {
        if (id.matches(Messages.DIGIT_MATCH)) {
            return Integer.parseInt(id);
        } else {
            return -1;
        }
    }

    private static Pair<Integer, Integer> getPaginationDefaults(Integer pageNumber, Integer pageSize) {
        int defaultPageNumber = (pageNumber == null || pageNumber <= 0) ? 1 : pageNumber;
        int defaultPageSize = (pageSize == null || pageSize <= 0) ? 10 : pageSize;

        return Pair.of(defaultPageNumber, defaultPageSize);
    }

    protected MenuEntry logout() {
        return new MenuEntry(Messages.LOGOUT_ENTRY, new Command(() -> {
            System.out.println(makeRequest(UserContext.getRefreshToken(), url + Messages.LOGOUT_CRITERIA, Messages.POST_METHOD, Messages.EMPTY_STRING));
            UserContext.restart();
            showMenu(Messages.MAIN_MENU);
        }), List.of(UserRole.COACH, UserRole.ADMIN, UserRole.COMPETITOR));
    }

    protected MenuEntry backToThePreviousMenu() {
        return new MenuEntry(Messages.BACK_TO_THE_PREVIOUS_MENU_ENTRY, new Command(() -> showMenu(Messages.LOGGED_IN_USER_MENU)), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));
    }

    protected MenuEntry goToMain() {
        return new MenuEntry(Messages.GO_TO_THE_MAIN_MENU_ENTRY, new Command(() -> showMenu(Messages.MAIN_MENU)), null);
    }


}

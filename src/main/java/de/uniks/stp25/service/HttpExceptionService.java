package de.uniks.stp25.service;

import de.uniks.stp25.util.NotificationHelper;

import javax.inject.Inject;

import static de.uniks.stp25.util.Constants.*;

public class HttpExceptionService {

    @Inject
    public HttpExceptionService() {
    }

    public void handleHttpException(int statusCode, NotificationHelper notificationHelper) {
        switch (statusCode) {
            case 400 -> notificationHelper.showError(ERROR_MESSAGE_VALIDATION_FAILED);
            case 401 -> notificationHelper.showError(ERROR_MESSAGE_TOKEN_FAILURE);
            case 429 -> notificationHelper.showError(ERROR_MESSAGE_RATE_LIMIT_REACHED);
            default -> notificationHelper.showError(ERROR_MESSAGE_UNKNOWN_ERROR_CODE);
        }
    }

    public void handleMessageHttpException(int statusCode, NotificationHelper notificationHelper) {
        switch (statusCode) {
            case 400 -> notificationHelper.showError(ERROR_MESSAGE_VALIDATION_FAILED);
            case 401 -> notificationHelper.showError(ERROR_MESSAGE_TOKEN_FAILURE);
            case 403 -> notificationHelper.showError(ERROR_MESSAGE_INACCESSIBLE_PARENT);
            case 404 -> notificationHelper.showError(ERROR_MESSAGE_NAMESPACE_OR_PARENT_NOT_FOUND);
            case 429 -> notificationHelper.showError(ERROR_MESSAGE_RATE_LIMIT_REACHED);
            default -> notificationHelper.showError(ERROR_MESSAGE_UNKNOWN_ERROR_CODE);
        }
    }
}

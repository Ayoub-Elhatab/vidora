package com.ayoub.vidora.enums;


import lombok.Getter;

/**
 * Kind of message shown by a Vidora dialog. Each kind picks its own icon and
 * the colours of the round badge behind it.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
@Getter
public enum AlertType {

    /** Something failed, red badge. */
    ERROR("fas-exclamation-circle", "dialog-badge-error"),

    /** Neutral information, blue badge. */
    INFO("fas-info-circle", "dialog-badge-info"),

    /** The user has to confirm an action, amber badge. */
    CONFIRM("fas-question-circle", "dialog-badge-confirm");

    /** Ikonli literal of the icon shown in the badge. */
    private final String iconLiteral;

    /** Style class applied to the badge to colour it. */
    private final String badgeStyleClass;

    AlertType(String iconLiteral, String badgeStyleClass) {
        this.iconLiteral = iconLiteral;
        this.badgeStyleClass = badgeStyleClass;
    }
}
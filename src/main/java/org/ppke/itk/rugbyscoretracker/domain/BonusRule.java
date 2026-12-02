package org.ppke.itk.rugbyscoretracker.domain;

/**
 * How bonus points are awarded in a competition.
 * LNR (Top 14): offensive bonus for 3 tries more than the opponent, defensive bonus for a loss by 5 points or fewer.
 * WORLD_RUGBY (World Cup): offensive bonus for 4 tries or more, defensive bonus for a loss by 7 points or fewer.
 */
public enum BonusRule {
    LNR,
    WORLD_RUGBY
}

-- 1. OUTING
CREATE TABLE outing (
    outing_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    outing_name VARCHAR(100) NOT NULL
);


-- 2. PARTICIPANTS
CREATE TABLE participants (
    participant_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    outing_id BIGINT NOT NULL,
    participant_name VARCHAR(100) NOT NULL,

    CONSTRAINT fk_participant_outing
        FOREIGN KEY (outing_id)
        REFERENCES outing(outing_id)
        ON DELETE CASCADE,

    -- Supports composite foreign keys to ensure
    -- participants belong to the correct outing.
    CONSTRAINT uq_participant_per_outing
        UNIQUE (participant_id, outing_id)
);


-- 3. ACTIVITIES
CREATE TABLE activities (
    activity_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    outing_id BIGINT NOT NULL,
    activity_name VARCHAR(100) NOT NULL,

    paid_by BIGINT NOT NULL,
    total_cost DECIMAL(10,2) NOT NULL
        CHECK (total_cost > 0),

    split_type VARCHAR(20) NOT NULL
        CHECK (split_type IN ('EQUAL', 'PERCENTAGE', 'CUSTOM')),

    -- Used only when split_type = PERCENTAGE.
    -- The same percentage is applied to every selected participant.
    split_percentage DECIMAL(5,2),

    CONSTRAINT chk_split_percentage
        CHECK (
            (split_type = 'PERCENTAGE'
                AND split_percentage BETWEEN 0.01 AND 100.00)
            OR
            (split_type IN ('EQUAL', 'CUSTOM')
                AND split_percentage IS NULL)
        ),

    CONSTRAINT fk_activity_outing
        FOREIGN KEY (outing_id)
        REFERENCES outing(outing_id)
        ON DELETE CASCADE,

    -- A participant who paid for an activity cannot be deleted
    -- until the activity is reassigned or deleted.
    CONSTRAINT fk_activity_payer
        FOREIGN KEY (paid_by, outing_id)
        REFERENCES participants(participant_id, outing_id)
        ON DELETE RESTRICT,

    -- Supports same-outing validation for activity participants.
    CONSTRAINT uq_activity_per_outing
        UNIQUE (activity_id, outing_id)
);


-- 4. ACTIVITY PARTICIPANTS
CREATE TABLE activity_participants (
    activity_id BIGINT NOT NULL,
    outing_id BIGINT NOT NULL,
    participant_id BIGINT NOT NULL,

    -- Used only for CUSTOM splitting.
    -- PERCENTAGE: input_value is a percentage.
    -- FIXED: input_value is a fixed rupee amount.
    input_type VARCHAR(10),
    input_value DECIMAL(10,2),

    -- Final calculated amount this participant owes
    -- for this activity.
    share_amount DECIMAL(10,2) NOT NULL
        CHECK (share_amount >= 0),

    CONSTRAINT pk_activity_participants
        PRIMARY KEY (activity_id, participant_id),

    CONSTRAINT chk_custom_input
        CHECK (
            (input_type = 'PERCENTAGE'
                AND input_value BETWEEN 0 AND 100)
            OR
            (input_type = 'FIXED'
                AND input_value >= 0)
            OR
            (input_type IS NULL AND input_value IS NULL)
        ),

    CONSTRAINT fk_ap_activity
        FOREIGN KEY (activity_id, outing_id)
        REFERENCES activities(activity_id, outing_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_ap_participant
        FOREIGN KEY (participant_id, outing_id)
        REFERENCES participants(participant_id, outing_id)
        ON DELETE CASCADE
);
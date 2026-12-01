CREATE TABLE IF NOT EXISTS Users (
    user_id         INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(255) NOT NULL UNIQUE,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL
);

-- USDA stores nutrition by portion of 100 g / ml
CREATE TABLE IF NOT EXISTS Foods (
    food_id                     INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name                        VARCHAR(255) NOT NULL,
    unit                        VARCHAR(2) NOT NULL,
    calories_kcal_per_100       DECIMAL(10, 3),
    protein_g_per_100           DECIMAL(10, 3),
    carbohydrates_g_per_100     DECIMAL(10, 3),
    total_fat_g_per_100         DECIMAL(10, 3),
    fiber_g_per_100             DECIMAL(10, 3),
    total_sugar_g_per_100       DECIMAL(10, 3),
    sodium_mg_per_100           DECIMAL(10, 3),
    saturated_fat_g_per_100     DECIMAL(10, 3),
    fdc_id                      VARCHAR(100),
    CONSTRAINT chk_foods_unit CHECK (unit IN ('g', 'ml')),
    CONSTRAINT unique_fdc_id UNIQUE (fdc_id),
    CONSTRAINT chk_foods_nutrition CHECK (
        calories_kcal_per_100 >= 0 AND protein_g_per_100 >= 0
        AND carbohydrates_g_per_100 >= 0 AND total_fat_g_per_100 >= 0
        AND fiber_g_per_100 >= 0 AND total_sugar_g_per_100 >= 0
        AND sodium_mg_per_100 >= 0 AND saturated_fat_g_per_100 >= 0
    )
);

CREATE TABLE IF NOT EXISTS FoodLogs (
    food_log_id     INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    food_id         INT NOT NULL,
    amount          DECIMAL(10, 3) NOT NULL,
    logged_date     DATE NOT NULL,
    CONSTRAINT fk_food_logs_user FOREIGN KEY (user_id)
        REFERENCES Users (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_food_logs_food FOREIGN KEY (food_id)
        REFERENCES Foods (food_id) ON DELETE RESTRICT,
    CONSTRAINT chk_food_logs_amount CHECK (amount > 0),
    INDEX idx_food_logs_user_date (user_id, logged_date)
);

CREATE TABLE IF NOT EXISTS WaterLogs (
    water_log_id    INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    amount_ml       DECIMAL(10, 3) NOT NULL,
    logged_date     DATE NOT NULL,
    CONSTRAINT fk_water_logs_user FOREIGN KEY (user_id)
        REFERENCES Users (user_id) ON DELETE CASCADE,
    CONSTRAINT chk_water_logs_amount CHECK (amount_ml > 0),
    CONSTRAINT unique_water_logs_user_date UNIQUE (user_id, logged_date)
);

CREATE TABLE IF NOT EXISTS ExerciseLogs (
    exercise_log_id     INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id             INT NOT NULL,
    exercise_type       VARCHAR(100) NOT NULL,
    duration_minutes    DECIMAL(10, 3) NOT NULL,
    calories_burned     DECIMAL(10, 3),
    logged_date         DATE NOT NULL,
    CONSTRAINT fk_exercise_logs_user FOREIGN KEY (user_id)
        REFERENCES Users (user_id) ON DELETE CASCADE,
    CONSTRAINT chk_exercise_type CHECK (CHAR_LENGTH(TRIM(exercise_type)) > 0),
    CONSTRAINT chk_exercise_duration CHECK (duration_minutes > 0),
    CONSTRAINT chk_exercise_calories CHECK (calories_burned IS NULL OR calories_burned >= 0),
    INDEX idx_exercise_logs_user_date (user_id, logged_date)
);

CREATE TABLE IF NOT EXISTS SleepLogs (
    sleep_log_id       INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id            INT NOT NULL,
    hours_slept        DECIMAL(4, 2) NOT NULL,
    sleep_quality      VARCHAR(20) NOT NULL,
    logged_date        DATE NOT NULL,
    CONSTRAINT fk_sleep_logs_user FOREIGN KEY (user_id)
        REFERENCES Users (user_id) ON DELETE CASCADE,
    CONSTRAINT chk_sleep_hours CHECK (hours_slept > 0 AND hours_slept <= 24),
    CONSTRAINT chk_sleep_quality CHECK (sleep_quality IN ('Poor', 'Fair', 'Good', 'Excellent')),
    CONSTRAINT unique_sleep_logs_user_date UNIQUE (user_id, logged_date)
);

CREATE TABLE IF NOT EXISTS PersonalGoals (
    user_id             INT NOT NULL PRIMARY KEY,
    calories_kcal       DECIMAL(10, 3),
    protein_g           DECIMAL(10, 3),
    carbohydrates_g     DECIMAL(10, 3),
    total_fat_g         DECIMAL(10, 3),
    fiber_g             DECIMAL(10, 3),
    total_sugar_g       DECIMAL(10, 3),
    sodium_mg           DECIMAL(10, 3),
    saturated_g         DECIMAL(10, 3),
    water_ml            DECIMAL(10, 3),
    sleep_hours         DECIMAL(10, 3),
    exercise_minutes    DECIMAL(10, 3),
    max_goals           JSON, -- target name -> true (maximum), false (minimum); omitted means minimum
    CONSTRAINT fk_personal_goals_user FOREIGN KEY (user_id)
        REFERENCES Users (user_id) ON DELETE CASCADE,
    CONSTRAINT chk_personal_goals_targets CHECK (
        calories_kcal >= 0 AND protein_g >= 0
        AND carbohydrates_g >= 0 AND total_fat_g >= 0
        AND fiber_g >= 0 AND total_sugar_g >= 0
        AND sodium_mg >= 0 AND saturated_g >= 0
        AND water_ml >= 0
        AND sleep_hours >= 0 AND sleep_hours <= 24
        AND exercise_minutes >= 0 AND exercise_minutes <= 1440
    )
);

CREATE TABLE IF NOT EXISTS Badges (
    badge_id        INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    type            VARCHAR(100) NOT NULL,
    number          INT NOT NULL,
    CONSTRAINT unique_badges_type_number UNIQUE (type, number),
    CONSTRAINT chk_badges_number CHECK (number > 0)
);

CREATE TABLE IF NOT EXISTS UserBadges (
    user_id         INT NOT NULL,
    badge_id        INT NOT NULL,
    earned_date     DATE NOT NULL,
    PRIMARY KEY (user_id, badge_id),
    CONSTRAINT fk_user_badges_user FOREIGN KEY (user_id)
        REFERENCES Users (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_user_badges_badge FOREIGN KEY (badge_id)
        REFERENCES Badges (badge_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS FrequentFoods (
    user_id         INT NOT NULL,
    food_id         INT NOT NULL,
    PRIMARY KEY (user_id, food_id),
    CONSTRAINT fk_frequent_foods_user FOREIGN KEY (user_id)
        REFERENCES Users (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_frequent_foods_food FOREIGN KEY (food_id)
        REFERENCES Foods (food_id) ON DELETE CASCADE
);

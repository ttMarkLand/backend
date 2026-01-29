-- Expert application detail (form snapshot)
CREATE TABLE `expert_application_detail` (
    `expert_application_id` bigint NOT NULL,

    `name` varchar(100) NOT NULL,
    `phone_number` varchar(20) NOT NULL,

    `bank_code` varchar(30) NOT NULL,
    `account_number` varchar(30) NOT NULL,
    `account_holder` varchar(100) NOT NULL,

    `agree_privacy` tinyint(1) NOT NULL,
    `agree_settlement` tinyint(1) NOT NULL,

    `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (`expert_application_id`),

    CONSTRAINT `fk_expert_application_detail_application`
        FOREIGN KEY (`expert_application_id`)
        REFERENCES `expert_applications` (`id`)
        ON DELETE CASCADE
)   ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
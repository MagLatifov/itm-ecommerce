--liquibase splitStatements:true stripComments:false contextSplit:;

-- Таблица для ShedLock. Гарантирует, что @Scheduled задачи выполняются только в одном экземпляре приложения.
CREATE TABLE shedlock (
    name VARCHAR(64) NOT NULL PRIMARY KEY,
    lock_until TIMESTAMP NOT NULL,
    locked_at TIMESTAMP NOT NULL,
    locked_by VARCHAR(255) NOT NULL
);

COMMENT ON TABLE shedlock IS 'Таблица для рапределения блокировок ShedLock';
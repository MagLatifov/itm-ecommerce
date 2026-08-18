--liquibase splitStatements:true stripComments:false contextSplit:;

-- Добавляем комментарии для колонок таблицы ShedLock

COMMENT ON TABLE shedlock IS 'Таблица для распределенных блокировок ShedLock';
COMMENT ON COLUMN shedlock.name IS 'Имя задачи (например, expireReservationsTask)';
COMMENT ON COLUMN shedlock.lock_until IS 'До какого времени заблокирована задача';
COMMENT ON COLUMN shedlock.locked_at IS 'Когда заблокирована задача';
COMMENT ON COLUMN shedlock.locked_by IS 'Какой инстанс приложения заблокировал задачу';
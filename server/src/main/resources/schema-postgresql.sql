CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    login VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS plants (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50),
    description TEXT,
    price INTEGER DEFAULT 0,
    image_url VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS user_plants (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    plant_id INTEGER REFERENCES plants(id),
    is_active BOOLEAN DEFAULT FALSE,
    growth_stage INTEGER DEFAULT 0,
    current_saturation INTEGER DEFAULT 50,
    last_watered_at TIMESTAMP,
    purchased_at TIMESTAMP DEFAULT NOW(),
    total_water_for_this_plant INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS water_logs (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    volume_ml INTEGER NOT NULL,
    recorded_at TIMESTAMP DEFAULT NOW(),
    user_plant_id INTEGER REFERENCES user_plants(id)
);

CREATE TABLE IF NOT EXISTS user_coins (
    user_id INTEGER PRIMARY KEY REFERENCES users(id),
    balance INTEGER DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_water_logs_user_date ON water_logs(user_id, recorded_at);
CREATE INDEX IF NOT EXISTS idx_user_plants_user ON user_plants(user_id);
CREATE INDEX IF NOT EXISTS idx_user_plants_active ON user_plants(user_id, is_active);

INSERT INTO plants (name, description, price, image_url)
SELECT 'Ромашка', 'Нежная и неприхотливая ромашка. Отличный выбор для начинающих!', 0, NULL
WHERE NOT EXISTS (SELECT 1 FROM plants WHERE name = 'Ромашка');

INSERT INTO plants (name, description, price, image_url)
SELECT 'Кактус', 'Стойкий кактус, который переживёт даже забывчивого хозяина.', 30, NULL
WHERE NOT EXISTS (SELECT 1 FROM plants WHERE name = 'Кактус');

INSERT INTO plants (name, description, price, image_url)
SELECT 'Роза', 'Королева цветов. Требует регулярного полива, но результат того стоит!', 80, NULL
WHERE NOT EXISTS (SELECT 1 FROM plants WHERE name = 'Роза');

INSERT INTO plants (name, description, price, image_url)
SELECT 'Подсолнух', 'Яркий и жизнерадостный подсолнух. Всегда тянется к солнцу!', 50, NULL
WHERE NOT EXISTS (SELECT 1 FROM plants WHERE name = 'Подсолнух');

INSERT INTO plants (name, description, price, image_url)
SELECT 'Бамбук', 'Быстрорастущий бамбук. Символ удачи и стойкости.', 100, NULL
WHERE NOT EXISTS (SELECT 1 FROM plants WHERE name = 'Бамбук');

INSERT INTO plants (name, description, price, image_url)
SELECT 'Орхидея', 'Изысканная орхидея. Для настоящих ценителей красоты.', 150, NULL
WHERE NOT EXISTS (SELECT 1 FROM plants WHERE name = 'Орхидея');

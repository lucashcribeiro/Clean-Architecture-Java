CREATE TABLE users (
    id            uuid PRIMARY KEY,
    email         text NOT NULL,
    first_name    text NOT NULL,
    last_name     text NOT NULL,
    password_hash text NOT NULL
);

CREATE UNIQUE INDEX ix_users_email ON users (email);

CREATE TABLE todo_items (
    id           uuid PRIMARY KEY,
    user_id      uuid    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    description  text    NOT NULL,
    due_date     timestamptz,
    priority     integer NOT NULL,
    is_completed boolean NOT NULL,
    completed_at timestamptz,
    created_at   timestamptz NOT NULL
);

CREATE INDEX ix_todo_items_user_id ON todo_items (user_id);

CREATE TABLE todo_item_labels (
    todo_item_id uuid NOT NULL REFERENCES todo_items (id) ON DELETE CASCADE,
    label        text NOT NULL
);

CREATE INDEX ix_todo_item_labels_todo_item_id ON todo_item_labels (todo_item_id);

CREATE TABLE refresh_tokens (
    id             uuid PRIMARY KEY,
    token          varchar(200) NOT NULL,
    user_id        uuid         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    expires_on_utc timestamptz  NOT NULL
);

CREATE UNIQUE INDEX ix_refresh_tokens_token ON refresh_tokens (token);

CREATE INDEX ix_refresh_tokens_user_id ON refresh_tokens (user_id);

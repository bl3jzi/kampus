CREATE SEQUENCE students_index_number_seq
    START 100000
    MINVALUE 100000
    MAXVALUE 999999;

CREATE TABLE students (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    index_number VARCHAR(6) NOT NULL UNIQUE
        DEFAULT nextval('students_index_number_seq')::text
        CHECK (index_number ~ '^[0-9]{6}$'),
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL
);

CREATE UNIQUE INDEX students_email_lower_key ON students (lower(email));

ALTER SEQUENCE students_index_number_seq
    OWNED BY students.index_number;

CREATE TABLE courses (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    ects INTEGER NOT NULL CHECK (ects BETWEEN 1 AND 10),
    CONSTRAINT courses_name_key UNIQUE (name)
);

CREATE TABLE class_groups (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_id INTEGER NOT NULL REFERENCES courses (id) ON DELETE CASCADE,
    lecturer VARCHAR(200) NOT NULL,
    day_of_week INTEGER NOT NULL CHECK (day_of_week BETWEEN 1 AND 7),
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    room VARCHAR(50) NOT NULL,
    capacity INTEGER NOT NULL CHECK (capacity > 0),
    taken INTEGER NOT NULL DEFAULT 0,
    version INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT class_groups_time_order_check CHECK (end_time > start_time),
    CONSTRAINT class_groups_taken_range_check CHECK (taken BETWEEN 0 AND capacity),
    CONSTRAINT class_groups_id_course_id_key UNIQUE (id, course_id)
);

CREATE INDEX class_groups_course_id_idx ON class_groups (course_id);

CREATE TABLE enrollment_rounds (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT enrollment_rounds_time_order_check CHECK (ends_at > starts_at)
);

CREATE TABLE enrollments (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id INTEGER NOT NULL REFERENCES students (id) ON DELETE RESTRICT,
    group_id INTEGER NOT NULL,
    course_id INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT enrollments_student_course_key UNIQUE (student_id, course_id),
    CONSTRAINT enrollments_group_course_fkey
        FOREIGN KEY (group_id, course_id)
        REFERENCES class_groups (id, course_id)
        ON DELETE RESTRICT
);

CREATE INDEX enrollments_group_id_idx ON enrollments (group_id);

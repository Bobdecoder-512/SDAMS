# SDAMS: Self Defence Academy Management System

A file-based management system for a self-defence academy. It handles staff, students, class schedules, bookings, payments, ratings, equipment inventory, problem reports, and attendance.

## Running the application

Needs a JDK 17 or newer. From the project folder run `./run.sh` (macOS / Linux) or `run.bat` (Windows),
or `javac -encoding UTF-8 -d out $(find src -name "*.java")` then `java -cp out sdams.Main`.
Log in with a staff ID or student ID from `data/staff.txt` or `data/student.txt`
(for example Instructor `I004` / `Wong@004`). How the window, login and role modules fit together,
and how to add your own module, is in [docs/framework/README.md](docs/framework/README.md).


## Table of Contents
- [Data Files](#data-files)
- [Role Access](#role-access)
- [Data Formats](#data-formats)
- [ID Prefixes](#id-prefixes)

---

## Data Files

### Staff
| Field | Description |
|---|---|
| `staff_id` | Unique ID (see [ID Prefixes](#id-prefixes)) |
| `name` | Full name |
| `password` | Login password |
| `role` | `manager` / `admin` / `instructor` / `facilities` / `attendance` |
| `contact_num` | Contact number |
| `gender` | Gender |
| `shift` | Facilities & attendance staff only, otherwise `null` |
| `date_hired` | Date hired |
| `specialization` | Instructors only, otherwise `null` |
| `years_of_experience` | Instructors only, otherwise `null` |

### Student
| Field | Description |
|---|---|
| `student_id` | Unique ID |
| `name` | Full name |
| `password` | Login password |
| `contact_num` | Contact number |
| `enrollment_date` | Date enrolled |
| `emergency_contact` | Emergency contact number |
| `dob` | Date of birth |
| `gender` | Gender |

### Schedule
| Field | Description |
|---|---|
| `class_id` | Unique ID |
| `title` | Class name (Karate, Taekwondo, etc.) |
| `instructor_id` | Links to **Staff** (instructor) |
| `date` | Class date |
| `time` | Class time |
| `price` | Class fee |
| `capacity` | Maximum seats |
| `booked` | Seats currently booked |
| `classroom` | Classroom / location |
| `status` | `active` / `cancelled` |

### Booking
| Field | Description |
|---|---|
| `booking_id` | Unique ID |
| `student_id` | Links to **Student** |
| `class_id` | Links to **Schedule** |
| `booking_date` | Date booked |
| `status` | `booked` / `rescheduled` / `cancelled` / `completed` |
| `payment_id` | Links to **Payment** |

### Payment
| Field | Description |
|---|---|
| `payment_id` | Unique ID |
| `student_id` | Links to **Student** |
| `class_id` | Links to **Schedule** |
| `booking_id` | Links to **Booking** |
| `amount` | Amount charged |
| `billing_date` | Date billed |
| `payment_date` | Date paid |
| `status` | `paid` / `pending` / `refunded` |
| `payment_method` | `online` / `card` |

### Rating
| Field | Description |
|---|---|
| `rating_id` | Unique ID |
| `student_id` | Links to **Student** |
| `instructor_id` | Links to **Staff** (instructor) |
| `class_id` | Links to **Schedule** |
| `rating` | Rating given |
| `comment` | Written feedback |
| `rating_date` | Date rated |

### Problem
| Field | Description |
|---|---|
| `problem_id` | Unique ID |
| `description` | Description of the problem |
| `reported_by` | Links to **Staff** (instructor) |
| `status` | `open` / `in progress` / `resolved` |
| `reported_date` | Date reported |
| `update_date` | Date last updated |
| `priority` | `low` / `medium` / `high` |
| `location` | Classroom where the problem occurred |

### Inventory
| Field | Description |
|---|---|
| `equipment_id` | Unique ID |
| `name` | Equipment name |
| `category` | Type of equipment |
| `stock_quantity` | Quantity in stock |
| `condition` | `new` / `good` / `damaged` |
| `last_order_date` | Date of last order |
| `vendor` | Supplier |

### Attendance
| Field | Description |
|---|---|
| `attendance_id` | Unique ID |
| `booking_id` | Links to **Booking** |
| `student_id` | Links to **Student** |
| `class_id` | Links to **Schedule** |
| `status` | `present` / `absent` / `late` |
| `date` | Class date |
| `marked_by` | Links to **Staff** (attendance officer) |
| `marked_time` | Time attendance was marked |
| `remark` | Optional note |

---

## Role Access

| Role | Files |
|---|---|
| **Manager** | Staff, Payment |
| **Admin** | Staff, Student, Payment |
| **Student** | Schedule, Booking, Payment, Rating |
| **Instructor** | Schedule (can add classes), Problem (linked with facilities officer), Rating |
| **Facilities Officer** | Inventory, Problem (linked with instructor) |
| **Attendance Officer** | Attendance |

---

## Data Formats

| Type | Format | Example |
|---|---|---|
| Date | `dd/mm/yyyy` | `05/11/2026` |
| Time | 24-hour, `00:00` to `23:59` | `14:30` |
| Contact number | 11 digits, no spaces | `01234596879` |
| Price | `RMxx.xx` | `RM25.00` |

## ID Prefixes

IDs use a prefix letter followed by a 3-digit number.

| Prefix | Role | Example |
|---|---|---|
| `M` | Manager | `M001` |
| `A` | Admin | `A001` |
| `S` | Student | `S001` |
| `I` | Instructor | `I001` |
| `F` | Facilities Officer | `F001` |
| `T` | Attendance Officer | `T001` |

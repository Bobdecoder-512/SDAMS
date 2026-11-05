# SDAMS
Self Defence Academy Management System

# details for each file
staff file
staff id
name
password (for login)
role (admin, instructor, facilities, attendance)
contact num
gender
shift (for facilities & attendance, other put null)
date hired
specialization (only for instructor, other put null)
year of experience ( only for instructor, other put null)

Student file
student id
name
password
cotact num
enrollment date
emergency contact
DOB
gender

Schedule file
class id
title (karate taekwondo and ...)
instructor id (link to staff file instructors' staff id)
date
time
price
capacity (max seats)
booked (current booked seat)
classroom
status (cancelled / active)

booking file
booking id
student id
class id
booking date
status (booked/rescheduled/cancelled/completed)
payment id (this must link to payment file)

payment file
payment id
student id
class id
booking id
amount
billing date
payment date
status (paid/pending/refunded)
payment method (online/card)

rating
rating id
student id
instructor id
class id
rating
comment
rating date

problem file
problem id
description
reported by (instructor id)
status (open/in progress/resolved)
reorted date
update date
priority (low/medium/high)
location (which classroom)

inventory file
equipment id
name
category (type of equipment)
stock quantity
condition (new/good/damaged)
last order date
vendor

Attendance file
attendance id
booking id
student id
class id
status (present/absent/late)
date (class date)
marked by (attendance officer id)
marked time
remark (optional)

-------------------------------------------------------------------------------------------

Files for each role
Manager
staff file
payment file

Admin
staff file
student file
payment file

Student
schedule file
booking file
payment file
rating file

instructor
schedule file (add)
problem file (link with facilities officer)
rating file

Facilities officer
inventory file
problem file (link with instructor)

Attendance officer
attendance file

-------------------------------------------------------------------------------------------

Variable format
ins_name
date format = dd/mm/yyyy
time: 00:00 ~ 23:59 (24 hours)
contact format = 01234596879 (11 numbers without spacing)

ID format = M001
M = manager
A = admin
S = student
I = instructor
F = facilities officer
T = attendance

price format = RM00.00

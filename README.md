## Database Schema Design

OnRecord uses a relational database with **four tables** to manage group outings, participants, activities, and flexible expense distribution.

### 1. Outing
Stores the details of each group outing.

| Column | Data Type | Description |
|---|---|---|
| outing_id | BIGINT (PK) | Unique outing identifier |
| outing_name | VARCHAR(100) | Name of the outing |
| split_type | VARCHAR(20) | Default splitting preference |

### 2. Participants
Stores participants belonging to an outing.

| Column | Data Type | Description |
|---|---|---|
| participant_id | BIGINT (PK) | Unique participant identifier |
| outing_id | BIGINT (FK) | References the associated outing |
| participant_name | VARCHAR(100) | Name of the participant |

### 3. Activities
Stores individual expenses or activities recorded under an outing.

| Column | Data Type | Description |
|---|---|---|
| activity_id | BIGINT (PK) | Unique activity identifier |
| outing_id | BIGINT (FK) | References the associated outing |
| activity_name | VARCHAR(100) | Name or description of the activity |
| paid_by | BIGINT (FK) | References the participant who paid |
| total_cost | DECIMAL(10,2) | Total cost of the activity |

### 4. Activity_Participants
A junction table that establishes the many-to-many relationship between activities and participants. It records which participants are involved in each activity and their respective expense shares.

| Column | Data Type | Description |
|---|---|---|
| activity_id | BIGINT (PK, FK) | References the associated activity |
| participant_id | BIGINT (PK, FK) | References the participant |
| share_amount | DECIMAL(10,2) | Calculated amount assigned to the participant |

The combination of `activity_id` and `participant_id` acts as a composite primary key.

### Relationships

- One outing can have multiple participants.
- One outing can contain multiple activities.
- One activity can involve multiple participants.
- One participant can be involved in multiple activities.
- Each activity records the participant who initially paid for it.

### Expense Splitting Workflow

1. A user creates an outing and adds participants.
2. Activities and their total costs are recorded under the outing.
3. Participants involved in each activity are selected.
4. The user chooses a splitting method: equal, percentage-based, or custom.
5. The Spring Boot backend calculates each participant's `share_amount`.
6. The calculated shares are stored in `Activity_Participants`.
7. These records are used to calculate individual balances and generate an optimized settlement summary.

### Design Considerations

- PostgreSQL `BIGINT` is used for identifiers.
- `VARCHAR` is used for names and splitting methods.
- `DECIMAL(10,2)` is used for monetary values to maintain precision.
- Foreign keys maintain referential integrity across tables.
- Expense shares are calculated and validated by the backend rather than trusted directly from frontend input.
- No authentication or permanent user accounts are required.



You actually got the core idea spot on!
JPA expects every database table to have one single Java object representing its primary key. When a database table uses two columns together as its primary key (a composite key), JPA can't hold two separate @Id variables cleanly on its own. So, you wrap those two columns into one single box (a separate Java class) and hand that box to JPA as the ID.
Here is the plain-English breakdown of each piece:

1. @Embeddable (The Box)

Think of @Embeddable as a sticker you put on a helper class. It tells JPA: "This class isn't its own database table. Instead, take all the fields inside this class and merge (embed) them directly as columns into whatever table uses it."

2. @EmbeddedId (Using the Box as the Primary Key)

In your main @Entity class, you put a single variable holding that helper class and mark it with @EmbeddedId. This tells JPA: "Use the fields inside this embedded box as the combined primary key for this table."

3. implements Serializable (Making the Box Safe to Move Around)

Serializable is a built-in Java interface that allows an object to be converted into a stream of bytes. JPA requires primary key classes to implement Serializable so it can safely store, cache, or transfer that ID object across memory or networks behind the scenes.

Real-World Analogy

Imagine a Passport + Visa needed together to enter a country.
• The Problem: The border gate (JPA) only has one slot to scan your ID.
• The Solution: You put your Passport and Visa inside a single clear plastic folder (@Embeddable). You hand that one folder to the scanner (@EmbeddedId). The scanner reads both documents inside at the same time as one combined ID.
Does that analogy make the pieces click better? If you want, we can walk through:
A super short code example without all the extra boilerplateHow to actually save and find a record using that composite key
Let me know what would help next!

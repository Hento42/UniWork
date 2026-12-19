# Useful Commands

**Regenerate the app:**
jhipster jdl chatbot-lab.jdl --force --skip-install
*Rename app in both global.json files*
./mvnw | tee run.log

**Starting the app:**
cd app
./mvnw
./mvnw | tee run.log
./npmw start (Live reload the front end)

**To get a token:**
TOKEN=$(curl -s -X POST http://localhost:8080/api/authenticate \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}' \
  | grep -o '"id_token" *: *"[^"]*"' | cut -d'"' -f4)

USER_TOKEN=$(curl -s -X POST $B/api/authenticate -H "Content-Type: application/json" -d '{"username":"user","password":"user"}' | grep -o '"id_token" *: *"[^"]*"' | cut -d'"' -f4)

B=http://localhost:8080
echo $TOKEN

**Week 7 commands:**
curl -i -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/llm-models
curl -i -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/llm-models/1
curl -i -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/conversations?page=0&size=3&sort=title,desc"


---

# Week 7

### Part 1
1. You would use GET /api/conversations instead, as the file path should be entities rather than actions.
2. Don't delete from a GET clause, message should be plural - messages, id shouldn't be in the query string but the path instead. DELETE /api/messages/123
3. GET /conversations/42/messages?sort=sentAt,desc&limit=10
4. GET /api/v2/llm-models?sort=contextWindow,desc&sort=name,asc

### Part 3
- DTO - Data Transfer Object, an object which carries data between processes. Aggregates that data that would have been sent by multiple calls so it only requires one call. This might affect Conversation and UserProfile as they have relationships with User through the builtInEntity.
- JPA annotations: @NotNull, @Size(max = 100), @Column(name = "name", length = 100, nullable = false, unique = true)
    Liquibase constraints: constraints nullable="false" unique="true" uniqueConstraintName="ux_llm_model__name"
- @Min(value = 1). Not in the changelog
- Conversation has a service class. ConversationResource calls conversationService.save()

### Part 4
curl -i http://localhost:8080/api/llm-models
401 Unauthorised - Didn't log in with the token
curl -i -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/llm-models
200 OK - Used the token
curl -i -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/llm-models/1
200 OK - Used the token, valid id number
curl -i -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/llm-models/99999
404 Not Found - Used the token, invalid id number
curl -i -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/conversations?page=0&size=3&sort=title,desc"
200 OK - Used the token, valid query options
curl -i -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -X POST http://localhost:8080/api/llm-models \
  -d '{"name":"my-model","provider":"uob","contextWindow":128000,"active":true}'
201 Created - Valid attributes given, correct permissions
curl -i -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -X POST http://localhost:8080/api/llm-models \
  -d '{"name":"bad-model","provider":"uob","contextWindow":0,"active":true}'
400 Bad Request - contextWindow was 0 which doesn't provide enough attributes
curl -i -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -X POST http://localhost:8080/api/llm-models \
  -d '{"name":"my-model","provider":"uob","contextWindow":128000,"active":true}'
500 Internal Server Error - Record already created

- X-Total-Count tells us the number of records in conversations, and the link gives the addresses of the first, last, next, and previous pages
- Java checks min(1), giving the 400 error. Database checks unique, giving the 500 error.
- The conversation's address is given by the Location header
  $ curl -i -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -X POST http://localhost:8080/api/conversations \
  -d '{"model":{"id":1},"owner":{"id":1},"archived":false,"startedAt":"2026-11-28T12:18:49Z","title":"week7Conv"}'
- The rule you would want is to ensure users can only see their own conversations.
  TOKEN=$(curl -s -X POST http://localhost:8080/api/authenticate \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"user"}' \
  | grep -o '"id_token" *: *"[^"]*"' | cut -d'"' -f4)
  curl -i -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/conversations?page=0&size=10"

### Part 5
- Refused to apply the rewritten changelog, the table has no pinned column so the request fails. The checksum detects a changeset edited after it ran.
- You would add the column to the changeset and keep the data, rather than resetting it.

### Part 6
- "Not Found" error on the LLM Model page, it is still calling api/llm-models (now a 404 error)
- Line 57 still has the old path, in the createLlmModel function
- Adding a shared prefix to every entity and all the test URLs

### Part 7
- Before the added support, gives a 500 Internal Server Error. It took '-startedAt' as the field name.
  "Sort expression '-startedAt: ASC' must only contain property references or aliases used in the select clause; If you really want to use something other than that for sorting, please use JpaSort.unsafe(…)"
- "sort= title" and "sort=+title", so it needs to check for a leading space as well
- The first if statement, lets any queries not starting with a '+','-',' ' through without changing them.


---

# Week 8

### Part 1
- The user can see both conversations, the one they made and the one owned by the admin. The missing rule is that a user should only see their own conversations.
- Because if the id changes and the number is hard-coded, this would break the program. This means changes update automatically.
- The files are un in order of the include lines in the master.xml file. To insert the data the tables need to have been created and the foreign keys need the rows they point to.

### Part 2
- Gives the login as "user" (status code 201)
- Error with code 400 - a field error for the "owner" field caused by the owner being required in the JDL. This could be changed by removing the @NotNull from the field or sending a DTO with no owner field
- Both the Angular page and curl send their requests through the service. A check in the Angular form runs in the browser, and the curl request above skips it.

### Part 3
- user: 2, admin: 3
- Error 404. This means the user cannot tell if the conversation they requested exists or not
- It reads the name given in the authentication process as the login of the user who sent the request. It returns a list and doesn't take Pageable, so it is all loaded in one response with no pages or count.
- deleteConversation, updateConversation, partialUpdateConversation.

### Part 4
- select m1_0.id,m1_0.content,m1_0.conversation_id,m1_0.role,m1_0.sent_at,m1_0.sequence from message m1_0 where m1_0.conversation_id=? order by m1_0.sequence
- It holds the owner rule, stopping a user being able to read the admin conversation

### Part 5
- Calling without a token gives a 401 error. Then, gives 200 status and returns the two active models
- As it goes through the lines from the top, it uses the first match it finds. This means it will require a login as it never reaches the permitAll line
- Leave out the id as it isn't necessary, and active as it is always true for this list. Just remove those values from the return record


---

# Week 9

### Part 1
- 8080: Spring Boot back-end. 9000: Front-end development server. A request to /api/conversations from port 9000 goes through proxy.conf.js to the port 8080 back-end.
- Took some time to rebuild the page but the change appeared on pagre refresh. For the back-end, it needs to be compiled and restarted before the changes show.
- The page loads just the front-end, so any requests to the back-end fail.

### Part 2
- GET http://localhost:9000/api/llm-models?sort=id,asc
  Bearer eyJhbGciOiJIU
- protected resourceUrl = this.applicationConfigService.getEndpointFor('api/llm-models');
- @for (llmModel of llmModels; track trackId(llmModel))
- entity.routes.ts maps llm-model to llm-model.routes.ts

### Part 3
- ?sort=sequence,desc
  It sends a request to the back-end of "GET /api/messages?size=20&eagerload=true&sort=sequence,desc"
- Link header. hasMorePage is true when the header has a next link. Given by JDL line "paginate Message with infinite-scroll"
- slice: a : b - Keeps the first (b-a) characters starting at a. It also uses formatMediumDatetime for sentAt

### Part 4
- Because the language changes, so having the separate titles in JSON files makes the switch between them easier
- The same page except the signed in text is replaces with the sign-in and registering links - @if (account() !== null)

### Part 5
1. git log --oneline -> Lists all the commits in the git history, including branches and merges
  git log --oneline -- app/src/main/resources/config/liquibase/changelog -> The same as above but only the commits affecting the specified file
2. grep -rn "owner_id" app/src/main/resources/config/liquibase/changelog -> Lists all the lines in all the changelogs with the column "owner_id"
  Created in 20261124134932_added_entity_Conversation.xml, inside <changeSet id="20261124134932-1" author="jhipster">
  Foreign key added in 20261124134932_added_entity_constraints_Conversation.xml, inside <changeSet id="20261124134932-2" author="jhipster">
3. grep -rn "setOwner" app/src/main/java -> Lines 137 and 142 of Conversation.java, Line 43 of ConversationService.java
  The matches in Conversation.java are the setter and the method which calls it, whereas it is actually set in ComversationService.java
4. grep -rn "findByOwnerLogin" app/src/main/java -> Found on line 143 of ConversationService.java and line 46 of ConversationRepository.java
  It runs a SELECT on conversation joined to jhi_user, and has a second query to count the rows.
5. grep -rn "resourceUrl" app/src/main/webapp/app/entities/message -> getEndpointFor('api/messages')
  The request goes to /api/messages
6. git show --stat <hash>
  git show <hash> -- app/src/main/webapp
  (hash from git log --oneline, of the part 3 commit)
  "git show --stat lists message.routes.ts and message.component.html. The change to defaultSort sorts the list by sequence when it opens. The slice pipe cuts each message to 60 characters."

- The app does start after the dit, with the error "1 changesets check sum
  config/liquibase/changelog/20261116000000_chatbot_data.xml::20261116000000-1::student was: 9:8aee625d... but is now: 9:66b582d5...
  Liquibase applies no changeset after the error, so a new changeset in another file would not run."
- "md5sum. Liquibase compares the checksum of each changeset in the file with the value it stored when the changeset ran."
- Add a new changeset in a new file listed in master.xml, as both changesets will be run on a new database.

### Part 6
- The address changes to ?sort=name,asc, but nothing else on the page changes and no request is sent. Reloading the page then send the reuired request and shows the rows in the required order: GET /api/v1/llm-models?sort=name,asc
- Curl gives the models by id order despite the sort statement, whilst the page shows them by name order
- /api/conversations has both, /api/llm-models has neither
- The models are sorted in the browser by refineData.
  As LlmModel has no paginate line, it doesn't take Pageable, and returns the findall() command with no use of sort.

### Part 7
- "sentAt is dayjs.Dayjs, role is keyof typeof MessageRole, and conversation is IConversation. The JSON of /api/messages gives id, title, startedAt, archived and pinned for the conversation. Message.java has @JsonIgnoreProperties(value = { "model", "owner" }) on the field, so the model and the owner are left out."
- sequence Integer required min(0) gives Validators.required and Validators.min(0)
  content String required maxlength(20000) gives Validators.required and Validators.max(20000)
- 400 Bad Request, field sequence, message "must be greater than or equal to 0".
  "This field should be at least 0" and the box is disabled on the form.
- A request can reach the back-end having bypassed the form, so it needs to be checked there as well. @Min(0) and @Valid are the entity checks it uses.

### Part 8
- user sees 2 conversations, whilst admin sees 3. The rule is line 143 of ConversationService.java (grep -rn "findByOwnerLogin" app/src/main/java)
- Error page! This page does not exist. Error code 404
- New conversation takes user (the logged in user at the time) as the owner. This could be changed by deleting the owner field from the html and taking @NotNull off Conversation.owner. "Also remove it from conversation-form.service.ts"

### Part 9
- One. Shows the conversation doc after the reload. Moving from one page of the app to another sends requests to /api (Fetch/XHR) and loads no new document.
- "<jhi-app>. Angular fills it in the browser. The page source has the element and the <script> tags of the front end, and no data."
- / is index.html, which holds no data and the permitAll line of SecurityConfiguration.java lets anyone load it, so it is a 200 valid request. However the data comes from /api/** which needs a login, so it gives a 401 error.

### Part 10
- GET /api/account. 401 Unauthorised status code
  (The two other requests are the translations (/i18n/en.json, 200) and GET /management/info (200).)
- Home, Language, Account
- .requestMatchers(mvc.pattern("/api/public/**")).permitAll()

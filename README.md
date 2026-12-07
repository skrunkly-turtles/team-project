# Team Project

For all team members, ensure that you read Instructions.md before proceeding.

## Table of Contents

* [Summary](#summary)
* [Tech Stack Requirements](#tech-stack-requirements)
* [User Stories](#user-stories)
* [Use Cases](#use-cases)
   * [Add a new Friend](#add-a-new-friend)
   * [Remove a Friend](#remove-a-friend)
   * [Accept a Friend Request](#accept-a-friend-request)
   * [Decline a Friend Request](#decline-a-friend-request)
   * [Explore and Filter Map Pins](#explore-and-filter-map-pins)
   * [Add a new Pin](#add-a-new-pin)
   * [Remove a Pin](#remove-a-pin)
   * [View a Pin](#view-a-pin)
   * [Look Up a Book](#look-up-a-book)
   * [Search Within a Book](#search-within-a-book)
   * [Select a Passage](#select-a-passage)
   * [Sign Up](#sign-up)
   * [Log In](#log-in)
   * [Edit Profile](#edit-profile)
   * [Change Username](#change-username)
   * [Change Password](#change-password)
   * [Recover Password](#recover-password)
   * [Log Out](#log-out)
   * [View Friend Profile](#view-friend-profile)
* [Minimal Viable Product (MVP)](#minimal-viable-product-mvp)
* [Structure (Classes, Interfaces, and Methods)](#structure-classes-interfaces-and-methods)
* [Resources & APIs](#resources--apis)
   * [Mapbox](#mapbox)
   * [Open Library](#open-library)
   * [Internet Archive](#internet-archive)

## Summary

A visual map that allows users to pin passages into real-world locations. Users can pin a short
excerpt from any opensource text they have seen to a real-world place. They can then share it with
the world, or their friends whom they may add.

## Tech Stack Requirements
* Java 17+
* Java Swing
* Git

## User Stories

1. I want to securely sign up and log in to access my profile and saved pins - Rohail (Logins)
2. I want to edit my display name, biography, profile picture, and username to personalize my account - Rohail (Profile and Account Settings)
3. I want to change or recover my password and securely log out to protect my account - Rohail (Account Security)
4. I want to view friends' profiles and shared pins to discover their saved passages - Rohail (Friend Profiles)
5. I want to be able to select passages from texts I have been reading - Taysen (Library)
6. I want to easily search for the book I want - Taysen (Library)
7. As a reader, I want to explore passage pins on a map and filter them to my own, my friends', or public pins so that I can find passages shared at places that interest me. - John (Maps)
8. As a reader, I want to choose whether a pin is public or visible only to my friends and me so that I can control who can see what I share. - John (Maps)
9. As a reader, I want to attach a book passage to a real-world location, with optional thoughts and a photo, so that I can share what that place means to me. - John (Maps)
10. I want to click on any pin available to me (friends' pins, my own pins, public pins) and
read its passage, see the place, and read the users thoughts. - Katelyn (Profile)
11. I want to be able to edit my profile to add/remove friends - Katelyn (Profile)
12. I want to be able to accept or decline friend requests when someone requests to be a friend. - Katelyn (Profile)
13. I want to be able to edit/remove pins from my profile- Katelyn (Profile)

## Use Cases
### Add a new Friend
**Primary Actor:** The User adding a new User as a friend

**Preconditions:** The User must be logged into their account, there is no pending Friend request between the two users, the other user exists.

**Trigger:** The User sends the request via a button

**Success Outcome:** The request is sent by the User and received by the other User

**Main Success Scenario:** 
1. The User chooses to send a Friend request
2. The User successfully sends a signal into the system, such that the system updates the status between two Users
3. The other User receives the Friend request
   
**Extensions:**
1. The system can not record the Friend request

### Remove a Friend
**Primary Actor:** The User removing another User

**Preconditions:** The User must be logged in, there must be an existing connection between the two Users

**Trigger:** The User chooses to delete another User from their friend list. 

**Success Outcome:** There is no longer a connection between the two 

**Main Success Scenario**:
1. The User chooses another User to remove a connection with
2. The User successfully changes the status of their connection such that they can no longer view each others' private Pins.

**Extensions:**
1. There is no connection between the two Users
2. One (or both) of the Users can still see Friend-only information
3. The system fails to record the removal of the other User
4. The other User does not exist anymore

### Accept a Friend Request
**Primary Actor:** The User accepting a Friend request they received

**Preconditions:** The User must be logged in, the other User must have a pending Friend request to them, the two Users are not already friends, the other User's account still exists.

**Trigger:** The User selects a request in their Friend requests list and clicks Accept.

**Success Outcome:** The two Users are now friends, and the request is no longer pending.

**Main Success Scenario:**
1. The User selects a pending Friend request from their list.
2. The User clicks Accept.
3. The system removes the pending request and adds each User to the other's friends list.
4. The system saves the change.
5. The User's Friends list and Friend requests list are updated on their profile.

**Extensions:**
1. No request is selected when the User clicks Accept.
2. There is no pending request from that User, for example because it was already handled.
3. The two Users are already friends.
4. The other User's account no longer exists.
5. The system cannot save the change, so the Users are not made friends.

### Decline a Friend Request
**Primary Actor:** The User declining a Friend request they received

**Preconditions:** The User must be logged in, the other User must have a pending Friend request to them.

**Trigger:** The User selects a request in their Friend requests list and clicks Decline.

**Success Outcome:** The request is removed, and the two Users are not friends.

**Main Success Scenario:**
1. The User selects a pending Friend request from their list.
2. The User clicks Decline.
3. The system removes the pending request from the User's account.
4. The system saves the change.
5. The request no longer appears in the User's Friend requests list.

**Extensions:**
1. No request is selected when the User clicks Decline.
2. There is no pending request from that User.
3. The system cannot save the change, so the request stays pending.
4. The two Users become friends even though the request was declined.

### Explore and Filter Map Pins

**Primary Actor:** A signed-in User.

**Preconditions:** The User is logged in.

**Trigger:** The User opens the home map or changes its pin filter.

**Success Outcome:** The map displays the accessible pins matching the selected filter.

**Main Success Scenario:**
1. The system displays the map and pins the User is permitted to access.
2. The User pans or zooms to explore a location.
3. The User chooses All accessible pins, My pins, Friends' pins, or Public pins.
4. The system updates the displayed markers to match that choice without granting access to additional pins.
5. The User may select a marker to continue to the View a Pin use case.

**Extensions:**
1. No pins match the filter: the map remains available with no matching markers.
2. Map tiles or saved pins cannot be loaded: the map cannot display the affected content until loading succeeds.
3. A pin is no longer accessible: the system does not disclose its details.

### Add a new Pin

**Primary Actor:** A signed-in User creating a Pin.

**Preconditions:** The User is logged into an existing account.

**Trigger:** The User chooses to add a Pin from the home map.

**Success Outcome:** A Pin owned by the current User is saved with the chosen location, passage, optional thoughts/photo, and visibility. It appears on the map and in the owner's My Pins list; other Users can access it according to its visibility.

**Main Success Scenario:**
1. The User chooses a location on the map and confirms it.
2. The User searches for a book and selects a passage of at most 250 words.
3. The system shows the selected location and passage for review.
4. The User optionally adds thoughts and a location photo, then chooses Public or Friends only.
5. The User confirms creation.
6. The system validates the information and saves the Pin under the signed-in User's account.
7. The system confirms success and refreshes the map to include the saved Pin.

**Extensions:**
1. A required location, passage, or visibility is missing, or the coordinates or passage length are invalid: the system reports the problem without saving a Pin.
2. The optional photo cannot be processed or stored: the system reports the problem and leaves the draft available for correction.
3. Saving fails: the system reports an error without confirming creation and keeps the draft available for retry.
4. The User goes back: their draft details are retained for further editing.
5. The User cancels or logs out: the unsaved creation flow is reset.

**Visibility Rules:**
- Public: any signed-in User may view the Pin.
- Friends only: only the owner and their friends may view the Pin.
- Visibility is selected as part of creating the Pin, rather than a separate creation flow.

### Remove a Pin
**Primary Actor:** The User removing the Pin.

**Preconditions:** The User must be logged in, the Pin must exist, the Pin they are removing is owned by that User.

**Trigger:** The User chooses to delete the Pin which they have created.

**Success Outcome:** The Pin no longer exists on the User's profile or on the map for anyone. The information is erased from database.  

**Main Success Scenario**:
1. The User chooses a Pin to remove.
2. The User deletes the Pin.
3. The Pin and its information is removed from the database.
4. The Pin is no longer visible by anyone.

**Extensions:**
1. The Pin does not exist before the User completes the delete.
2. The Pin is not owned by the User.
3. The information and object still exist within the database afterwards.
4. Other Users are still able to view the deleted Pin. 

### View a Pin
**Primary Actor:** The User trying to view the Pin.

**Precondition:** The User is logged in, the Pin exists, and the User has permissions to view the Pin they are accessing.

**Trigger:** The User asks the system to retrieve a Pin.

**Success outcome:** The information for the Pin is displayed on the screen.

**Main Success Scenario:**
1. The User asks the system to retrieve a Pin.
2. The system finds the Pin and its corresponding information.
3. The information is formatted and displayed on the screen. If the User is the Pin owner, they have a choice to edit. Otherwise, they do not.

**Extensions:**
1. The system can not find the Pin.
2. The system allows the User to view/edit a Pin they do not have access to.
3. The system does not allow the User to view/edit a Pin they should have access to.
4. The system opens the incorrect Pin.
5. The incorrect information is displayed.

### Look For a Book
**Primary Actor:** The User searching for a Book to select a Passage from.

**Preconditions:** The User is logged in, they have selected a Pin location, and are connected to the internet

**Trigger:** The User enters a title and clicks Search, then picks a result and clicks Open.

**Success Outcome:** A list of matching books is shown, and the chosen book's text opens in the reader.

**Main Success Scenario:**
1. The User enters part of a book title and clicks Search.
2. The system searches the library for freely readable books that match the title.
3. The system shows the matching books (title, author, and first publication year).
4. The User selects a book and clicks Open.
5. The system loads the full text of the book.
6. The book opens in the reader, ready to be searched and selected from.

**Extensions:**
1. The User searches with an empty title, so the system asks them to enter a book title.
2. The library can not be reached, so the system asks the User to try again.
3. No books match the search, so the system reports that none were found.
4. The User clicks Open without choosing a book, so the system asks them to select one first.
5. The chosen book has no available text, or its text can not be loaded, so it does not open.

### Search Within a Book
**Primary Actor:** The User looking for a Passage in a Book.

**Preconditions:** The User has opened a Book in the reader.

**Trigger:** The User types a word or phrase into "Find in book" and clicks Find.

**Success Outcome:** Every match is highlighted in the book's text, and the User can step through them.

**Main Success Scenario:**
1. The User types a word or phrase and clicks Find.
2. The system searches the book's text, ignoring upper and lower case, and also matching part of a word.
3. The system highlights each match and shows how many there are (for example "2 of 12").
4. The system shows the first few matches with the text around them.
5. The User clicks Next or Previous to move between matches, and the reader scrolls to each one.

**Extensions:**
1. The User searches with an empty term, so the system asks them to enter a search term.
2. The book does not contain the term, so the system reports that no matches were found.
3. The term is so common that matches reach the system's limit, so only the first matches are shown.

### Select a Passage
**Primary Actor:** The User choosing the a Passage for a new Pin.

**Preconditions:** The User is logged in, is adding a Pin, and has opened a book in the reader.

**Trigger:** The User highlights text in the reader and clicks Select passage.

**Success Outcome:** The passage is saved with its book, and is attached to the Pin the User is creating.

**Main Success Scenario:**
1. The User highlights some text in the book.
2. The User clicks Select passage.
3. The system checks that the passage is between 1 and 250 words.
4. The system saves the passage together with its book, title, and author.
5. The passage is highlighted in the reader and passed back to the add a new Pin flow.

**Extensions:**
1. No text is highlighted, so the system asks the User to select some text first.
2. The passage is longer than 250 words, so the system reports its length and the limit.
3. The highlighted range is outside the book's text, so the system asks the User to select again.
4. The book's text can not be loaded, so the User is asked to open the book again.

### Sign Up

**Primary Actor:** The User creating an account.

**Preconditions:** The User is not logged in and does not already have an account with the provided credentials.

**Trigger:** The User chooses to create a new account.

**Success Outcome:** A new account is created and the User's information is saved.

**Main Success Scenario:**

1. The User selects Sign Up.
2. The User enters the required account information.
3. The User enters and confirms their password.
4. The system validates the information and checks whether the account already exists.
5. The system creates the account and saves the User's information.
6. The User receives confirmation that the account was created.

**Extensions:**

1. The User enters invalid or incomplete information.
2. The username or email is already registered.
3. The passwords do not match.
4. The system fails to create or save the account.

### Log In
**Primary Actor:** The User logging into an existing account.

**Preconditions:** The User has an existing account and is not currently logged in.

**Trigger:** The User chooses to log into their account.

**Success Outcome:** The User is authenticated and can access their profile and saved pins.

**Main Success Scenario:**

1. The User selects Log In.
2. The User enters their login credentials.
3. The system verifies the provided credentials.
4. The system establishes an authenticated session for the User.
5. The User is directed to the main application.
6. The User can access their profile and saved information.

**Extensions:**

1. The User enters incorrect login credentials.
2. The account does not exist.
3. Required fields are missing.
4. The system fails to authenticate the User.

### Edit Profile
**Primary Actor:** The User editing their profile.

**Preconditions:** The User must be logged into their account.

**Trigger:** The User selects Edit Profile from Account Settings.

**Success Outcome:** The User's profile information is updated and saved.

**Main Success Scenario:**

1. The User opens Account Settings.
2. The User chooses to edit their profile.
3. The system displays the User's current profile information.
4. The User changes their display name, biography, or profile picture.
5. The User saves their changes.
6. The system validates and saves the updated information.
7. The updated information is displayed on the User's profile.

**Extensions:**

1. The User enters invalid profile information.
2. The selected profile picture cannot be processed or saved.
3. The system fails to save the changes.
4. The updated information is not displayed correctly.

### Change Username
**Primary Actor:** The User changing their username.

**Preconditions:** The User must be logged into their account.

**Trigger:** The User selects Change Username from Account Settings.

**Success Outcome:** The User's username is updated without losing their account information, friends, or pins.

**Main Success Scenario:**

1. The User opens Account Settings.
2. The User selects Change Username.
3. The User enters a new username.
4. The system checks whether the username is valid and available.
5. The system updates the User's username.
6. The system preserves the User's existing friendships, friend requests, and pins.
7. The updated username is displayed in the application.

**Extensions:**

1. The new username does not meet the required conditions.
2. The username is already taken by another User.
3. The system fails to update the username.
4. The User's existing account information is not preserved correctly.

### Change Password
**Primary Actor:** The User changing their account password.

**Preconditions:** The User must be logged into their account.

**Trigger:** The User selects Change Password from Account Settings.

**Success Outcome:** The User's password is successfully updated.

**Main Success Scenario:**

1. The User opens Account Settings.
2. The User selects Change Password.
3. The User enters their current password.
4. The User enters and confirms a new password.
5. The system verifies the current password and validates the new password.
6. The system updates the User's password.
7. The User receives confirmation that their password was changed.

**Extensions:**

1. The User enters an incorrect current password.
2. The new password does not meet the required conditions.
3. The new password and confirmation do not match.
4. The system fails to update the password.

### Recover Password
**Primary Actor:** The User recovering their account password.

**Preconditions:** The User has an existing account associated with an email address.

**Trigger:** The User selects Forgot Password from the Login screen.

**Success Outcome:** The User resets their password and can log in using the new password.

**Main Success Scenario:**

1. The User selects Forgot Password.
2. The User enters their email address.
3. The system requests a password recovery email through Supabase Authentication.
4. The User receives an email containing a password recovery link.
5. The User opens the link, which connects to the running application.
6. The application displays a password reset popup.
7. The User enters and confirms a new password.
8. The system verifies the recovery credentials and updates the password.
9. The User can log in using their new password.

**Extensions:**

1. The User enters an invalid email address.
2. The recovery email cannot be delivered.
3. The recovery link is invalid, expired, or has already been used.
4. The new password does not meet the required conditions.
5. The new password and confirmation do not match.
6. The system fails to update the password.

### Log Out
**Primary Actor:** The User logging out of their account.

**Preconditions:** The User must be logged into their account.

**Trigger:** The User selects Log Out from the account menu or Account Settings.

**Success Outcome:** The User's active session is ended and the application returns to the Login screen.

**Main Success Scenario:**

1. The User opens the account menu or Account Settings.
2. The User selects Log Out.
3. If logout confirmation is enabled, the system asks the User to confirm.
4. The User confirms that they want to log out, if required.
5. The system ends the User's current session.
6. The application returns to the Login screen.

**Extensions:**

1. The User cancels the logout confirmation.
2. The system fails to end the session.
3. The User remains logged in despite selecting Log Out.

### View Friend Profile
**Primary Actor:** The User viewing a friend's profile.

**Preconditions:** The User must be logged in and have an existing friendship with the other User.

**Trigger:** The User selects a friend from their Friends list.

**Success Outcome:** The selected friend's profile information and accessible shared pins are displayed.

**Main Success Scenario:**

1. The User opens their Friends list.
2. The User selects a friend whose profile they want to view.
3. The system checks whether the User has permission to access the friend's profile.
4. The system retrieves the friend's profile information and shared pins.
5. The system displays the friend's username, display name, biography, and profile picture.
6. The system displays the pins that the User is permitted to view.
7. The User can view the friend's profile and shared pins without modifying their information.

**Extensions:**

1. The selected friend no longer exists.
2. The Users are no longer friends.
3. The User does not have permission to view the selected profile.
4. The system fails to retrieve the friend's information.
5. The friend has no shared pins available to the User.

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| John Wu | Explore and filter accessible map pins; create and save a Pin at a selected location with a book passage, optional thoughts/photo, and a Public or Friends-only audience. |
| Taysen Victory | Look up a book by title, search within its text, and select a passage of at most 250 words to attach to a Pin. |

## Structure (Classes, Interfaces, and Methods)

The following are folders, structured to their uses:

Models: 
* Book
* Coordinate
* Passage
* Pin
* User

[//]: # (Library &#40;Taysen&#41;: book search, the reader, and passage selection)
[//]: # (* `use_case/lookup`: `LookUpBook` &#40;search by title, open a book&#41; and `SearchInBook` &#40;find text in a book&#41;)
[//]: # (* `use_case/select_passage`: `SelectPassage` &#40;cut, check, and save a passage&#41;)
[//]: # (* `interface_adapter/reader`: controllers, presenters, and states for the three use cases above)
[//]: # (* `data_access/LibraryApiDataAccessObject`: calls the library APIs below)
[//]: # (* `view`: `LookUpBookView`, `ReaderView`, `BookSelectionPanel`, and the shared `Theme` for fonts, colours, and buttons)

## Resources & APIs
### Mapbox
**API Name:** Mapbox Static Tiles API.

**Documentation:** [Mapbox Static Tiles API](https://docs.mapbox.com/api/maps/static-tiles/)

**How it is used in the program:** The home map requests street-map tiles for the displayed area and zoom level. JXMapViewer displays these tiles in Swing and supports panning and zooming. The application overlays accessible Pin markers at their saved coordinates and lets the User choose a location for a new Pin. Mapbox supplies the map imagery; Pin information is saved separately by the application's persistence layer.

**Map setup:** Set `MAPBOX_ACCESS_TOKEN` in the `app.Main` run configuration. See [MAP_SETUP.md](MAP_SETUP.md) for map setup and interaction details, and [supabase/README.md](supabase/README.md) for online persistence configuration.

### Open Library
**API Name:** Open Library Search API.

**Documentation:** [Open Library Search API](https://openlibrary.org/dev/docs/api/search)

**How it is used in the program:** When the User searches for a book, the application sends the title to `openlibrary.org/search.json`, asking only for books that can be read freely. Each result gives the title, author, first publication year, and the Internet Archive id that is used to open the book. The first 15 results are shown in the Look Up a Book screen. The program is limited to 3 requests per second, and subject to API availability. 

### Internet Archive
**API Name:** Internet Archive download service.

**Documentation:** [Internet Archive developer documentation](https://archive.org/developers/)

**How it is used in the program:** When the User opens a book, the application downloads its scanned (OCR) text from `archive.org/download` using the id from Open Library. The text is shown in the reader, where the User can search it and select a passage. Scanned text may contain errors or missing pages, so the reader says so.

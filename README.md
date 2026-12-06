# Team Project

For all team members, ensure that you read Instructions.md before proceeding.

### Summary

A visual map that allows users to pin passages into real-world locations. Users can pin a short
excerpt from any opensource text they have seen to a real-world place. They can then share it with
the world, or their friends whom they may add.

### Tech Stack Requirements
* Java 17+
* Java Swing
* Git

### User Stories

1. I want to securely sign up and log in to access my profile and saved pins - Rohail (Logins)
2. I want to edit my display name, biography, profile picture, and username to personalize my account - Rohail (Profile and Account Settings)
3. I want to change or recover my password and securely log out to protect my account - Rohail (Account Security)
4. I want to view friends' profiles and shared pins to discover their saved passages - Rohail (Friend Profiles)
5. I want to be able to select passages from texts I have been reading - Taysen (Library)
6. I want to easily search for the book I want - Taysen (Library)
7. I want to be able to place the pin anywhere I wish - John (Maps)
8. I want to set the pin as public or friends only - John (Maps)
9. I want to be able to edit or delete my pins - John (Maps)
10. I want to click on any pin available to me (friends' pins, my own pins, public pins) and
read its passage, see the place, and read the users thoughts. - Katelyn (Profile)
11. I want to create a pin by choosing a location and a passage from a book, and optionally add my thoughts and a photo, so I can share what the place means to me. - John & Katelyn (Profile and Maps)
12. I want to be able to edit my profile to add/remove friends - Katelyn (Profile)
13. I want to be able to accept or decline friend requests when someone requests to be a friend. - Katelyn (Profile)
14. I want to be able to edit/remove pins from my profile- Katelyn (Profile)

### Use Cases
#### Add a new Friend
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

#### Remove a Friend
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

#### Accept a Friend Request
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

#### Decline a Friend Request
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

#### Add a new Pin
**Primary Actor:** The User adding a new Pin on their profile

**Preconditions:** The User must be logged into their account, they must have filled out a viable location, picked a passage, and chosen a visibility.

**Trigger:** The User clicks Create Pin. 

**Success Outcome:** A new Pin is saved onto the User's profile with all the inputted information correctly. 

**Main Success Scenario:** 
1. The User clicks Create Pin
2. The User inputs all the required fields to create a Pin.
3. The User saves the Pin to their profile
4. The system saves the Pin to correspond to the User and all its relevant information
5. The Pin is visible to others depending on the privacy settings the User has set for the Pin
   
**Extensions:**
1. Not all required fields were inputted to create the Pin.
2. A Pin was created despite incorrectly inputted fields.
3. The Pin was not saved to correspond to the (correct) User.
4. Not all the information was correctly saved to the Pin.
5. The Pin is not visible on the map or on the User's profile to the correct subset of people.

#### Remove a Pin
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

#### View a Pin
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

#### Sign Up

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

#### Log In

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

#### Edit Profile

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

#### Change Username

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

#### Change Password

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

#### Recover Password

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

#### Log Out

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

#### View Friend Profile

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

### Structure (Classes, Interfaces, and Methods)

The following are folders, structured to their uses:

Models: 
* Book
* Coordinate
* Passage
* Pin
* User

### Resources & APIs
* MapBox for map API
* Project Gutenberg for book access. Note that this site only has opensource books, without copyright.
We may supplement this with any access we may have with the UofT library - though this will require
authentication. 

### ReadME Instructions

Please keep this up-to-date with information about your project throughout the term.

The readme should include information such as:
- a summary of what your application is all about
- a list of the user stories, along with who is responsible for each one
- information about the API(s) that your project uses
- screenshots or animations demonstrating current functionality

By keeping this README up-to-date,
your team will find it easier to prepare for the final presentation
at the end of the term.

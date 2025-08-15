
# Login (Successful)
**Start:** Max launches “Die Reise von Catan” and sees the Login screen. He already has an account named "maxSpieler" with the password "Geheim01!".  
**Action:** Max enters his username "maxSpieler" and his password "Geheim01!". He selects "Sign In".  
**Result:** Max is now successfully logged in. He sees the next screen.

# Login Failed (Incorrect Password)
**Start:** Johannes launches “Die Reise von Catan” and sees the Login screen. He has an account named "Johannes" with the correct password "Nwc!e4w".  
**Action:** Johannes enters his username "Johannes" and an incorrect password "geheim1". He selects sign in and clicks "Sign In".  
**Result:** The login screen shows an error message: "Invalid credentials. Please try again".

# Login Failed (Account Does Not Exist)
**Start:** Julia launches “Die Reise von Catan” and sees the Login screen. She does not have an account.  
**Action:** Julia enters "Julia" as the username and "meinPw1!" as the password, selects “sign in” and presses Enter.  
**Result:** The login screen shows an error message: "Account does not Exist".

# Sign Up Failed (Password Bad)
**Start:** Fred launches “Die Reise von Catan” and sees the Login screen. He does not have an account.  
**Action:** Fred enters "Fred" as the username, selects “Sign Up” and "abc" as the password and presses Enter.  
**Result:** The login screen shows an error message: "Bad Password".

# Display Online Users
**Start:** Max is successfully logged in and sees the lobby screen.  
**Action:** Max looks at the "Users" section.  
**Result:** Max sees a list of currently logged-in users "User", "Anna", "Ben" in the "Users" section.

# Display Available Games
**Start:** Anna is successfully logged in and sees the lobby screen.  
**Action:** Anna looks at the "Games" section.  
**Result:** Anna sees a list of available games "GameXY" in the "Games" section.

# Send Direct Message
**Start:** Ben is in the lobby and sees "Anna" in the "Users" list. He wants to send her a message.  
**Action:** Ben clicks the "Msg" button next to "Anna". He types "Hello Anna!" in the "New Message" field and clicks "send".  
**Result:** The message "Hello Anna!" appears in Ben's "Messages" list. The "New Message" field is cleared. Anna receives the message.

# Receive New Direct Message
**Start:** Anna is in the lobby and looking at her message list. Ben has just sent her a message.  
**Action:** Anna sees the “!” popping up right next to Ben's name and clicks on “Msg” and sees all old and new messages.  
**Result:** A new message from "Ben" with the content "Hello Anna!" automatically appears in Anna's "Messages" list and any old message too.

# Delete Own Message
**Start:** Max is in the lobby and sees his message "Old Message 1" in the "Messages" section with another user, which he no longer wants to see.  
**Action:** Max clicks the "X" icon next to "Old Message 1".  
**Result:** The message "Old Message 1" disappears from Max's and the other user’s "Messages" list.

# Logout
**Start:** Lisa is logged in and is on the lobby screen. She wants to log out.  
**Action:** Lisa clicks the "Logout" button below the user list.  
**Result:** Lisa is logged out and sees the login screen again. Her name is no longer available in the Users section.

# Create Own Game
**Start:** Max is in the lobby and wants to create a new game for himself and his friends.  
**Action:** Max clicks the “Create Own Game” button. (Assumption: A dialog appears asking for a game-specific settings, a name and a password. Max enters “Max’s Game” and a password, then confirms.)  
**Result:** Max is redirected to the “Game Stage” for “Max’s Game”. For other users, “Max’s Game” appears in the “Games” list in the lobby.

# Join Password-Protected Game (Successful)
**Start:** Anna is in the lobby and sees “GameXY” in the “Games” list. She knows the correct password.  
**Action:** Anna clicks on “GameXY”. She sees the password entry screen, enters the correct password (“******”), and confirms by pressing Enter.  
**Result:** Anna is successfully redirected to the “Game Stage” for “GameXY” and sees the list of participants.

# Join Password-Protected Game (Incorrect Password)
**Start:** Ben is in the lobby and clicks on the password-protected game “GameXY”. He sees the password entry screen.  
**Action:** Ben enters an incorrect password (“falsch123”) and confirms.  
**Result:** Ben sees an error message “Incorrect Password” on the password screen and is redirected back to the lobby. He does not join the game.

# Display Participants in Game Stage
**Start:** Max has joined the “Game Stage” for “GameXY”.  
**Action:** Max looks at the “Active Users” section.  
**Result:** Max sees a list of users currently present “User 1”, “User 2”, etc.

# Set Ready Status
**Start:** Anna is in the “Game Stage” for “GameXY”. Next to her name, a red cross (or no symbol) indicates that she is not ready.  
**Action:** Anna clicks the “Set Ready” button.  
**Result:** The symbol next to Anna’s name in the “Active Users” list changes to a green checkmark. The button changes to “Set Unready”.

# Unset Ready Status
**Start:** Ben is in the “Game Stage” and has already marked himself as ready (green checkmark next to his name).  
**Action:** Ben clicks the button again “Set Unready”.  
**Result:** The symbol next to Ben’s name changes back to a red cross, indicating he is no longer ready. The button text changes back to “Set Ready”.

# Leave Game Stage
**Start:** Lisa is in the “Game Stage” for “GameXY”, but the game has not started yet. She decides not to participate.  
**Action:** Lisa clicks the “Leave Game” button.  
**Result:** Lisa is removed from the “Active Users” list of the Game Stage and is redirected to the lobby screen.

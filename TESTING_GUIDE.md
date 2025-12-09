# Testing Guide

## ✅ Completed Fixes

### 1. Real-Time Updates on Customer Side
- **Fixed**: Customer view now updates automatically when agent responds
- **How it works**: WebSocket receives updated message and updates the existing message in the list
- **No refresh needed**: Response appears instantly

### 2. CSV Data Import
- **Status**: ✅ 66 messages imported successfully
- **Total Messages**: 74 (including 8 existing + 66 from CSV)
- **Urgent Messages**: 27 detected automatically
- **All messages**: Have urgency scores and breakdowns calculated

## Testing Steps

### Test 1: Real-Time Customer Updates

1. **Open Customer View**:
   - Go to http://localhost:3000
   - Select "Customer"
   - Enter User ID: `208` (or any user from CSV)
   - You should see messages from CSV

2. **Open Agent Portal** (in another browser tab/window):
   - Select "Agent"
   - Enter agent name: `Test Agent`
   - Find a message from User 208

3. **Agent Responds**:
   - Click on User 208's message
   - Type a response: "Thank you for your message. We will process your request soon."
   - Click "Send Response"

4. **Verify Real-Time Update**:
   - Go back to Customer view (User 208)
   - **Response should appear automatically** without refreshing
   - Check timestamp - should be recent

### Test 2: CSV Messages in Agent Portal

1. **Open Agent Portal**:
   - Login as any agent
   - You should see 74 messages total

2. **Check Urgent Messages**:
   - Click "Urgent" filter button
   - Should show 27 urgent messages
   - Messages should have red URGENT badge

3. **Check Message Details**:
   - Click on any urgent message
   - Click "Why urgent?" to see breakdown
   - Should show:
     - Matched keywords
     - Matched regex patterns
     - Score breakdown

4. **Test Search**:
   - Use search bar: "loan approval"
   - Should find relevant messages
   - Try: "payment failed"
   - Try: "batch number"

### Test 3: Urgency Detection

**High Urgency Examples** (from CSV):
- User 208: "Why was my application rejected" → Should be URGENT
- User 8647: "Application was rejected... desperately need the cash" → Should be URGENT
- User 1245: "batch number" → Should be URGENT

**Medium Urgency Examples**:
- User 218: "I will pay on sunday" → Medium urgency
- User 5000: "payment which is late" → Medium urgency

**Low Urgency Examples**:
- User 2035: "Ok" → Low urgency
- User 3643: "Alright. Thanks." → Low urgency

### Test 4: Follow-Up Boost

1. **Send First Message** (as User 100):
   - "When will my loan be approved?"
   - Note the urgency score

2. **Send Follow-Up** (same User 100, within 2 hours):
   - "Any update? Still waiting."
   - Check urgency breakdown
   - Should show "Follow-up: +2.0"

### Test 5: Message Response Flow

1. **Customer sends message**:
   - User 208: "I need help with my loan"
   - Message appears in agent portal

2. **Agent responds**:
   - Agent: "We are looking into your request"
   - Response saved

3. **Customer sees response**:
   - Should appear in real-time
   - No page refresh needed

## Expected Results

### Agent Portal
- ✅ 74 total messages visible
- ✅ 27 urgent messages (red badge)
- ✅ Messages sorted by urgency first, then time
- ✅ Search works correctly
- ✅ "Why urgent?" breakdown shows details
- ✅ Can respond to messages
- ✅ Responses appear in customer view in real-time

### Customer View
- ✅ Can see all messages for their user ID
- ✅ Messages sorted newest first
- ✅ Agent responses appear in real-time
- ✅ No duplicates
- ✅ Clean, simple UI

### CSV Import
- ✅ 66 messages imported
- ✅ All have urgency scores
- ✅ Urgent messages flagged
- ✅ Breakdown stored for each message

## Verification Commands

```bash
# Check total messages
curl http://localhost:8080/api/messages/stats

# Check urgent messages
curl "http://localhost:8080/api/messages/urgent?page=0&size=5"

# Check specific user messages
curl "http://localhost:8080/api/messages/user/208"

# Search messages
curl "http://localhost:8080/api/messages/search?query=loan%20approval"
```

## Common Issues & Solutions

### Issue: Customer not seeing agent response
**Solution**: 
- Check WebSocket connection in browser console
- Verify backend is sending WebSocket updates
- Check if message.userId matches customer userId

### Issue: Messages not appearing
**Solution**:
- Refresh agent portal
- Check if CSV import completed
- Verify database connection

### Issue: Urgency not detected
**Solution**:
- Check message content for keywords
- View "Why urgent?" breakdown
- Verify urgency score in message details


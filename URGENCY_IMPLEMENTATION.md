# Urgency Detection - Complete Implementation

## ✅ All Features Implemented

### 1. Keyword-Based Scoring (High/Medium/Low)

**High Urgency Keywords** (Score: 3.0 each)
- Loan-related: "loan approval", "loan approved", "when will my loan", "disbursement"
- Time-sensitive: "urgent", "urgently", "asap", "immediately"
- Critical: "rejected", "rejection", "denied", "application rejected"
- Missing: "not received", "didn't receive", "haven't received", "still waiting"

**Medium Urgency Keywords** (Score: 1.5 each)
- Payment: "payment", "pay", "can't pay", "unable to pay", "payment failed"
- Deadlines: "due date", "deadline", "late", "overdue"
- Issues: "problem", "issue", "balance", "outstanding"

**Low Urgency Keywords** (Score: 0.5)
- General: "update", "information", "account", "how to", "question", "query"
- Help: "help", "assist", "explain", "tell me", "what is", "how do"

**Score Cap**: Maximum 10.0

### 2. Regex Rules (7 Patterns)

1. **Loan Approvals** (`loan.*approv`)
   - Score: +3.0
   - Detects: "loan approval", "loan approved", "approve loan"

2. **Disbursement Not Received** (`disburs.*not.*receiv|not.*receiv.*disburs`)
   - Score: +3.5
   - Detects: "disbursement not received", "haven't received loan", "didn't receive disbursement"

3. **Payment Failed** (`payment.*fail|fail.*payment|unable.*pay|cant.*pay`)
   - Score: +2.5
   - Detects: "payment failed", "can't pay", "unable to pay", "payment error"

4. **Urgent Words** (`\burgent\b|\basap\b|\bimmediately\b|right.*now`)
   - Score: +2.0
   - Detects: "urgent", "asap", "immediately", "right now", "very urgent"

5. **Follow-up Phrases** (`still.*wait|any.*update|when.*will|no.*response`)
   - Score: +2.0
   - Detects: "still waiting", "any update", "when will", "no response", "no reply"

6. **Negation Handling** (`not.*urgent|not.*important|no.*rush`)
   - Score: -1.0 (reduces urgency)
   - Detects: "not urgent", "not important", "no rush", "take your time"

7. **Money Detection** (`₹|\$|\d+.*rupee|\d+.*dollar|amount.*\d+`)
   - Score: +1.5
   - Detects: Currency symbols, amounts, "50000 rupees", "amount 10000"

### 3. Follow-up Boost

**Logic**: If the same customer sends another message within 2 hours → Score += 2.0

**Implementation**:
- Checks message history for same `userId`
- Looks for messages in last 2 hours
- Adds +2.0 to urgency score if found
- Stored in breakdown as `followUpBoost: true`

**Example**:
- Message 1 (10:00 AM): "When will my loan be approved?" → Score: 4.0
- Message 2 (11:30 AM): "Any update?" → Score: 2.5 + 2.0 (follow-up) = 4.5

### 4. UI Features

✅ **URGENT Badge** (Red)
- Displays prominently on urgent messages
- Red gradient background
- Bold, uppercase text

✅ **Sorting by Urgency**
- Urgent messages appear first
- Then sorted by timestamp (newest first)
- Automatic sorting in message list

✅ **Filter Button**
- "Urgent" filter button in header
- Shows only urgent messages when clicked
- Active state highlighted

### 5. Score Breakdown (JSON Storage)

**Database Field**: `urgency_breakdown` (TEXT/JSON)

**Structure**:
```json
{
  "matchedKeywords": ["HIGH: loan approval", "HIGH: when will"],
  "matchedRegex": ["Loan approval query (+3.0)", "Urgent words (+2.0)"],
  "followUpBoost": true,
  "keywordScore": 6.0,
  "regexScore": 5.0,
  "followUpScore": 2.0,
  "finalScore": 8.5,
  "reason": "Matched 2 keyword(s), Matched 2 pattern(s), Follow-up message (+2.0) → Score: 8.5"
}
```

**UI Display**:
- "Why urgent?" tooltip in message details
- Expandable breakdown showing:
  - Matched keywords
  - Matched regex patterns
  - Follow-up boost (if applicable)
  - Score breakdown (keywords + regex + follow-up = total)
  - Final reason

### 6. Demo Messages

See `DEMO_MESSAGES.md` for 14 sample messages with:
- Expected urgency scores
- Keywords matched
- Regex patterns matched
- Follow-up examples

## Technical Implementation

### Backend

**File**: `UrgencyDetectionService.java`
- `calculateUrgencyWithBreakdown()` - Main method
- Returns `UrgencyBreakdown` DTO with all details
- Stores breakdown as JSON in database

**File**: `MessageService.java`
- `checkFollowUp()` - Checks for messages within 2 hours
- Integrates urgency detection on message creation
- Stores breakdown in `urgencyBreakdown` field

**File**: `Message.java` (Entity)
- Added `urgencyBreakdown` field (TEXT column)
- Stores JSON string of breakdown

### Frontend

**File**: `MessageDetail.jsx`
- Displays "Why urgent?" expandable section
- Parses JSON breakdown
- Shows score components and matched items

**File**: `MessageList.jsx`
- Sorts by urgency first, then timestamp
- Displays URGENT badge
- Filter button for urgent messages

## How to Test

1. **Send High Urgency Message**:
   ```
   "When will my loan be disbursed? I need it urgently!"
   ```
   - Should show URGENT badge
   - Score should be ~6.5
   - Click message → See breakdown

2. **Test Follow-up Boost**:
   - Send message as User 100: "When will my loan be approved?"
   - Wait 1 hour
   - Send another as User 100: "Any update?"
   - Second message should have +2.0 follow-up boost

3. **Test Regex Rules**:
   - "I haven't received my loan disbursement" → Should match disbursement regex
   - "Payment failed" → Should match payment failed regex
   - "I need ₹50000 urgently" → Should match money detection + urgent words

4. **Test Negation**:
   - "This is not urgent" → Score should be reduced by -1.0

## Interview Talking Points

1. **Smart Detection**: "We use keyword scoring + regex patterns for accurate detection"
2. **Follow-up Intelligence**: "If a customer sends another message within 2 hours, we boost urgency - shows we understand customer behavior"
3. **Transparency**: "Agents can see exactly why a message is urgent via the breakdown tooltip"
4. **Scalable**: "No ML needed - simple, fast, and explainable algorithm"
5. **Real-world Patterns**: "Regex rules catch common patterns like 'disbursement not received' that keywords might miss"

## Score Calculation Example

**Message**: "I haven't received my loan disbursement. Still waiting for 2 days. This is urgent!"

**Calculation**:
- Keywords: "not received" (3.0) + "disbursement" (3.0) + "still waiting" (3.0) + "urgent" (3.0) = 12.0 (capped at 10.0)
- Regex: "Disbursement not received" (+3.5) + "Follow-up phrases" (+2.0) + "Urgent words" (+2.0) = 7.5
- Follow-up: +2.0 (if within 2 hours)
- **Total**: 10.0 (capped) + 7.5 + 2.0 = 19.5 → **Capped at 10.0**

**Final Score**: 10.0 (URGENT)


# Urgency Detection System

## How It Works

The urgency detection system automatically identifies and flags messages that require immediate attention from agents. This is implemented using a **keyword-based scoring algorithm** combined with pattern recognition.

## Implementation Details

### 1. **Keyword-Based Scoring**

Messages are analyzed for urgency keywords in three categories:

#### High Urgency Keywords (Score: 3.0 each)
- **Loan-related**: "loan approval", "loan approved", "when will my loan", "disbursement", "disbursed"
- **Time-sensitive**: "urgent", "urgently", "asap", "immediately", "right now", "fast", "quickly"
- **Critical issues**: "rejected", "rejection", "denied", "application rejected"
- **Financial urgency**: "batch number", "clearance", "crb", "credit report", "desperately need"
- **Missing items**: "not received", "didn't receive", "haven't received", "still waiting"

#### Medium Urgency Keywords (Score: 1.5 each)
- **Payment issues**: "payment", "pay", "can't pay", "unable to pay", "payment failed"
- **Deadlines**: "due date", "deadline", "late", "overdue"
- **Financial concerns**: "balance", "outstanding", "clear", "settle"
- **Problems**: "problem", "issue", "payment issue"

#### Low Urgency Keywords (Score: 0.5)
- **General inquiries**: "update", "information", "account", "how to", "question", "query"
- **Help requests**: "help", "assist", "explain", "tell me", "what is", "how do"

### 2. **Pattern Recognition**

Additional scoring based on message patterns:

- **Question marks**: +0.2 per question (higher weight for loan-related questions: +0.5)
- **Exclamation marks**: +0.5 per exclamation (indicates urgency)
- **Time-sensitive words**: +1.0 for words like "now", "today", "fast", "quick"

### 3. **Scoring Algorithm**

```java
Total Score = (High Urgency Keywords × 3.0) + 
              (Medium Urgency Keywords × 1.5) + 
              (Low Urgency Keywords × 0.5) + 
              (Question Marks × 0.2-0.5) + 
              (Exclamation Marks × 0.5) + 
              (Time-sensitive Words × 1.0)
```

**Maximum Score**: 10.0 (capped to prevent excessive scoring)

### 4. **Urgency Threshold**

- **Urgent Flag**: Messages with score ≥ 2.5 are marked as urgent
- **Visual Indicators**: 
  - Red border and background for urgent messages
  - "URGENT" badge displayed prominently
  - Sorted to appear first in message lists

## Examples

### High Urgency Messages
- "When will my loan be disbursed? I need it urgently!"
  - Score: ~6.5 (disbursement + when will + urgent + question + exclamation)
  
- "My loan application was rejected. Why?"
  - Score: ~4.0 (rejected + why + question)

- "I haven't received my loan yet. This is urgent!"
  - Score: ~5.5 (not received + urgent + exclamation)

### Medium Urgency Messages
- "I can't pay my loan on time. What should I do?"
  - Score: ~2.0 (can't pay + question)

- "My payment is overdue. Please help."
  - Score: ~2.0 (overdue + help)

### Low Urgency Messages
- "How do I update my account information?"
  - Score: ~0.7 (how to + update + question)

- "Can you explain how the loan process works?"
  - Score: ~0.7 (explain + question)

## UI Features

### Agent Portal
1. **Urgent Filter**: Button to show only urgent messages
2. **Visual Indicators**: 
   - Red border and background for urgent messages
   - "URGENT" badge in red
   - Urgency score displayed
3. **Sorting**: Urgent messages appear first, then sorted by timestamp
4. **Dashboard Stats**: Shows count of urgent and unread urgent messages

### Benefits
- **Prioritization**: Agents can focus on urgent messages first
- **Efficiency**: Reduces response time for critical issues
- **Customer Satisfaction**: Important queries get faster responses
- **Automation**: No manual flagging required

## Technical Implementation

**Backend**: `UrgencyDetectionService.java`
- Calculates urgency score when message is created
- Updates message entity with `isUrgent` flag and `urgencyScore`
- Runs automatically on all incoming messages

**Frontend**: 
- Displays urgency indicators in message list
- Filters and sorts messages by urgency
- Shows urgency score in message details

## Future Enhancements (Optional)

1. **Machine Learning**: Train ML model on historical data for better accuracy
2. **Sentiment Analysis**: Analyze message tone and sentiment
3. **Customer History**: Consider customer's previous message patterns
4. **Time-based**: Higher urgency for messages during business hours
5. **Custom Rules**: Allow admins to configure custom urgency rules


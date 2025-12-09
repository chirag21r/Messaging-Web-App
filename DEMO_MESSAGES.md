# Demo Messages for Urgency Detection

Use these messages to demonstrate the urgency detection system:

## High Urgency Messages (Score ≥ 2.5)

1. **Loan Disbursement**
   - Message: "When will my loan be disbursed? I need it urgently!"
   - Expected: URGENT (Score ~6.5)
   - Keywords: "when will", "loan", "disbursed", "urgently"
   - Regex: Loan approval query, Urgent words

2. **Disbursement Not Received**
   - Message: "I haven't received my loan disbursement yet. Still waiting for 2 days."
   - Expected: URGENT (Score ~5.5)
   - Keywords: "not received", "disbursement", "still waiting"
   - Regex: Disbursement not received, Follow-up phrases

3. **Loan Rejection**
   - Message: "Why was my loan application rejected? I need money urgently!"
   - Expected: URGENT (Score ~5.0)
   - Keywords: "why was", "rejected", "urgently"
   - Regex: Loan approval query, Urgent words

4. **Payment Failed**
   - Message: "My payment failed. I can't pay my loan. Please help!"
   - Expected: URGENT (Score ~4.5)
   - Keywords: "payment failed", "can't pay"
   - Regex: Payment failed

5. **Emergency Need**
   - Message: "I desperately need ₹50000. When can I get my loan approved? ASAP!"
   - Expected: URGENT (Score ~7.0)
   - Keywords: "desperately need", "when can", "loan approved", "asap"
   - Regex: Loan approval, Money detection, Urgent words

## Medium Urgency Messages (Score 1.5 - 2.4)

6. **Payment Issue**
   - Message: "I can't pay my loan on time. What should I do?"
   - Expected: MEDIUM (Score ~2.0)
   - Keywords: "can't pay", "payment"
   - Regex: Payment failed

7. **Overdue Payment**
   - Message: "My payment is overdue. I need to clear it."
   - Expected: MEDIUM (Score ~2.0)
   - Keywords: "overdue", "payment", "clear"

8. **Follow-up on Payment**
   - Message: "Any update on my payment? Still waiting for confirmation."
   - Expected: MEDIUM (Score ~2.5 with follow-up boost)
   - Keywords: "payment", "still waiting"
   - Regex: Follow-up phrases
   - Follow-up: +2.0 if sent within 2 hours

## Low Urgency Messages (Score < 1.5)

9. **Account Update**
   - Message: "How do I update my account information?"
   - Expected: LOW (Score ~0.7)
   - Keywords: "how do", "update", "account"

10. **General Query**
    - Message: "Can you explain how the loan process works?"
    - Expected: LOW (Score ~0.7)
    - Keywords: "explain", "how", "loan"

11. **Information Request**
    - Message: "What is the interest rate for loans?"
    - Expected: LOW (Score ~0.5)
    - Keywords: "what is", "question"

12. **Not Urgent**
    - Message: "This is not urgent. Just wanted to know about account features."
    - Expected: LOW (Score ~0.3, reduced by negation)
    - Keywords: "not urgent", "account"
    - Regex: Negation handling (-1.0)

## Follow-up Boost Examples

13. **First Message** (User 100)
    - Message: "When will my loan be approved?"
    - Time: 10:00 AM
    - Score: ~4.0

14. **Follow-up Message** (Same User 100, within 2 hours)
    - Message: "Any update? Still waiting."
    - Time: 11:30 AM (1.5 hours later)
    - Score: ~4.5 (original) + 2.0 (follow-up boost) = ~6.5
    - Should be marked URGENT

## Testing Instructions

1. Send these messages as different users
2. Check the urgency score and breakdown
3. Verify URGENT badge appears for high urgency messages
4. Test follow-up boost by sending 2 messages from same user within 2 hours
5. Check "Why urgent?" tooltip in message details
6. Verify sorting - urgent messages appear first


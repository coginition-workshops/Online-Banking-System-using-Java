# Retrospective Reports

## Online Banking System - Java Modernization Project

**Project:** Online Banking System Java Upgrade  
**Document Version:** 1.0  
**Date:** February 2, 2026

---

## Sprint 1 Retrospective

**Sprint Duration:** Weeks 1-2  
**Sprint Goal:** Establish build infrastructure and implement critical security fixes  
**Retrospective Date:** End of Week 2  
**Facilitator:** Scrum Master

---

### 1. Sprint Summary

| Metric | Value |
|--------|-------|
| Story Points Committed | 45 |
| Story Points Completed | 45 |
| Velocity | 45 |
| Team Satisfaction | 4.2/5 |
| Sprint Goal Achievement | 100% |

---

### 2. What Went Well

#### 2.1 Technical Achievements

| Achievement | Impact | Team Member |
|-------------|--------|-------------|
| PreparedStatement implementation completed ahead of schedule | All 24 SQL queries secured | Development Team |
| BCrypt integration smooth with at-rest library | No custom crypto code needed | Security Champion |
| Maven build setup streamlined development | Consistent builds across environments | DevOps |
| Try-with-resources pattern adoption | Eliminated resource leaks | Development Team |
| Unit test coverage exceeded target (22% vs 20%) | Better code confidence | QA Lead |

#### 2.2 Process Improvements

| Improvement | Benefit |
|-------------|---------|
| Daily security-focused code reviews | Caught potential vulnerabilities early |
| Pair programming on complex security code | Knowledge sharing, fewer defects |
| Automated linting in CI | Consistent code style |
| Clear Definition of Done | No ambiguity on completion criteria |

#### 2.3 Team Collaboration

| Positive | Details |
|----------|---------|
| Cross-functional collaboration | Security team embedded in sprint |
| Knowledge sharing sessions | BCrypt best practices shared |
| Quick impediment resolution | AutoCloseable issue fixed same day |
| Stakeholder engagement | Regular demos kept stakeholders informed |

**Team Quotes:**

> "The security-first approach really paid off. We're not just modernizing, we're making the system significantly more secure." - Developer

> "Having the security team involved from day one prevented us from making common mistakes." - Tech Lead

> "The Maven setup saved us hours of manual dependency management." - DevOps Engineer

---

### 3. What Could Be Improved

#### 3.1 Technical Challenges

| Challenge | Impact | Root Cause | Proposed Solution |
|-----------|--------|------------|-------------------|
| No database for integration testing | Medium | Environment not provisioned | Request test database for Sprint 2 |
| Low test coverage for data classes | Medium | Can't test without DB | Implement database mocking |
| SpotBugs warnings not addressed | Low | Time constraints | Allocate time in Sprint 2 |
| Java 21 unavailable | Low | Infrastructure limitation | Work with IT to upgrade |

#### 3.2 Process Gaps

| Gap | Impact | Proposed Solution |
|-----|--------|-------------------|
| No integration test environment | High | Set up Docker-based test environment |
| Manual deployment to test | Medium | Automate deployment pipeline |
| Documentation created at end | Low | Document as we go |
| Limited performance testing | Medium | Add performance tests to Sprint 2 |

#### 3.3 Communication Issues

| Issue | Impact | Proposed Solution |
|-------|--------|-------------------|
| Late stakeholder feedback | Low | Schedule mid-sprint demos |
| Security requirements unclear initially | Medium | Create security checklist upfront |

**Team Quotes:**

> "We need a proper test database. Unit tests alone don't give us confidence in the data layer." - QA Lead

> "The SpotBugs warnings are nagging me. We should address them before they accumulate." - Developer

> "Would be nice to have Java 21 for virtual threads, but Java 17 works fine for now." - Tech Lead

---

### 4. Action Items

#### 4.1 High Priority

| Action | Owner | Due Date | Status |
|--------|-------|----------|--------|
| Set up test database environment | DevOps | Week 3 | In Progress |
| Implement database mocking with Mockito | Dev Team | Sprint 2 | Planned |
| Add connection pooling (HikariCP) | Dev Team | Sprint 2 | Planned |
| Fix SpotBugs high-priority warning | Dev Team | Sprint 2 | Planned |

#### 4.2 Medium Priority

| Action | Owner | Due Date | Status |
|--------|-------|----------|--------|
| Create CI/CD pipeline | DevOps | Week 4 | Planned |
| Add CSRF protection to backlog | PO | Sprint Planning | Done |
| Schedule security penetration test | Security | Week 5 | Planned |
| Document environment setup | Dev Team | Sprint 2 | Planned |

#### 4.3 Low Priority

| Action | Owner | Due Date | Status |
|--------|-------|----------|--------|
| Upgrade to Java 21 | IT | Q2 | Backlog |
| Add serialVersionUID to servlets | Dev Team | Sprint 2 | Planned |
| Improve Javadoc coverage | Dev Team | Ongoing | Backlog |

---

### 5. Retrospective Metrics

#### 5.1 Team Health Check

| Dimension | Score (1-5) | Trend | Notes |
|-----------|-------------|-------|-------|
| Delivering Value | 4.5 | ↑ | Security improvements highly valued |
| Easy to Release | 3.5 | → | Need CI/CD pipeline |
| Fun | 4.0 | ↑ | Team enjoys modernization work |
| Health of Codebase | 4.0 | ↑ | Significant improvement from legacy |
| Learning | 4.5 | ↑ | BCrypt, Jakarta EE, modern Java |
| Mission | 4.5 | ↑ | Clear goals, visible progress |
| Pawns or Players | 4.0 | → | Good autonomy |
| Speed | 4.0 | ↑ | Maven improved build times |
| Suitable Process | 4.0 | → | Scrum working well |
| Support | 4.5 | ↑ | Good stakeholder support |
| Teamwork | 4.5 | ↑ | Strong collaboration |

#### 5.2 Happiness Index

```
Team Happiness Over Sprint 1:
5 ┤
4 ┤    ●───●───●───●───●
3 ┤●───●
2 ┤
1 ┤
  └────────────────────────
  Day 1  3   5   7   9  10

Trend: Improving as sprint progressed
Final Score: 4.2/5
```

---

### 6. Lessons Learned

#### 6.1 Technical Lessons

| Lesson | Context | Application |
|--------|---------|-------------|
| PreparedStatement is non-negotiable | SQL injection is trivial to exploit | Always use parameterized queries |
| BCrypt cost factor matters | Too low = insecure, too high = slow | Cost 12 is good balance |
| AutoCloseable enables try-with-resources | Forgot to implement interface | Always implement for resource classes |
| Maven simplifies dependency management | Manual JAR management was error-prone | Use build tools from start |

#### 6.2 Process Lessons

| Lesson | Context | Application |
|--------|---------|-------------|
| Security team involvement early | Caught issues before code review | Embed security in sprint team |
| Clear DoD prevents ambiguity | Everyone knew when "done" | Maintain detailed DoD checklist |
| Pair programming for complex code | BCrypt integration went smoothly | Use for security-critical code |

#### 6.3 Communication Lessons

| Lesson | Context | Application |
|--------|---------|-------------|
| Regular demos build trust | Stakeholders appreciated visibility | Continue mid-sprint demos |
| Document decisions as made | Had to recall why certain choices | Keep decision log |

---

### 7. Kudos and Recognition

| Team Member | Recognition |
|-------------|-------------|
| Security Champion | Excellent guidance on BCrypt implementation |
| DevOps Engineer | Quick Maven setup enabled team productivity |
| QA Lead | Thorough test case design |
| Tech Lead | Clear technical direction |
| Entire Team | Achieved sprint goal with high quality |

---

### 8. Retrospective Format Used

**Format:** Start-Stop-Continue

**Start:**
- Integration testing with database
- Performance testing
- Mid-sprint stakeholder demos
- Automated deployment

**Stop:**
- Manual dependency management (now using Maven)
- Plaintext password storage (now using BCrypt)
- URL parameter credentials (now using sessions)

**Continue:**
- Security-focused code reviews
- Pair programming for complex code
- Daily standups
- Sprint demos
- Automated linting

---

## Sprint 2 Retrospective (Template)

**Sprint Duration:** Weeks 3-4  
**Sprint Goal:** Establish testing infrastructure and increase coverage  
**Retrospective Date:** End of Week 4  
**Status:** PLANNED

### Planned Discussion Topics

1. Integration test environment effectiveness
2. Database mocking approach
3. Connection pooling implementation
4. Test coverage improvement
5. CI/CD pipeline progress

---

## Sprint 3 Retrospective (Template)

**Sprint Duration:** Weeks 5-6  
**Sprint Goal:** Implement additional security controls  
**Retrospective Date:** End of Week 6  
**Status:** PLANNED

### Planned Discussion Topics

1. CSRF protection implementation
2. Rate limiting effectiveness
3. Audit logging completeness
4. Security testing results
5. Performance impact of security controls

---

## Cumulative Retrospective Insights

### Recurring Themes

| Theme | Frequency | Status |
|-------|-----------|--------|
| Need for test database | Sprint 1 | Action planned |
| Security-first approach | Sprint 1 | Continue |
| Automation benefits | Sprint 1 | Expand |

### Improvement Velocity

| Sprint | Actions Identified | Actions Completed | Completion Rate |
|--------|-------------------|-------------------|-----------------|
| Sprint 1 | 10 | - | In Progress |
| Sprint 2 | TBD | TBD | - |
| Sprint 3 | TBD | TBD | - |

### Team Satisfaction Trend

```
Satisfaction Score
5.0 ┤
4.5 ┤
4.0 ┤    ●
3.5 ┤
3.0 ┤
    └──────────────────
    Sprint 1  2  3  4

Current: 4.2/5
Target: 4.5/5
```

---

## Appendix A: Retrospective Facilitation Guide

### Pre-Retrospective Checklist

- [ ] Book meeting room / video call
- [ ] Prepare retrospective board (physical or digital)
- [ ] Gather sprint metrics
- [ ] Review previous action items
- [ ] Send reminder to team

### Retrospective Agenda (90 minutes)

| Time | Activity | Duration |
|------|----------|----------|
| 0:00 | Welcome and ground rules | 5 min |
| 0:05 | Review previous action items | 10 min |
| 0:15 | Data gathering (What went well/could improve) | 20 min |
| 0:35 | Generate insights (Group and discuss) | 25 min |
| 1:00 | Decide what to do (Action items) | 20 min |
| 1:20 | Close retrospective | 10 min |

### Ground Rules

1. Vegas Rule: What's said here stays here
2. Prime Directive: Everyone did their best given what they knew
3. No blame, focus on improvement
4. Everyone participates
5. One conversation at a time

---

## Appendix B: Action Item Tracking

### Sprint 1 Action Items Status

| ID | Action | Owner | Due | Status | Notes |
|----|--------|-------|-----|--------|-------|
| A1-01 | Set up test database | DevOps | Week 3 | In Progress | Docker compose being created |
| A1-02 | Implement database mocking | Dev Team | Sprint 2 | Planned | Using Mockito |
| A1-03 | Add connection pooling | Dev Team | Sprint 2 | Planned | HikariCP selected |
| A1-04 | Fix SpotBugs warning | Dev Team | Sprint 2 | Planned | Random object issue |
| A1-05 | Create CI/CD pipeline | DevOps | Week 4 | Planned | GitHub Actions |
| A1-06 | Add CSRF to backlog | PO | Done | Complete | Prioritized for Sprint 3 |
| A1-07 | Schedule pen test | Security | Week 5 | Planned | Vendor selected |
| A1-08 | Document env setup | Dev Team | Sprint 2 | Planned | README update |
| A1-09 | Upgrade to Java 21 | IT | Q2 | Backlog | Low priority |
| A1-10 | Add serialVersionUID | Dev Team | Sprint 2 | Planned | 3 servlet classes |

---

**Document Control:**
- Version: 1.0
- Created: February 2, 2026
- Last Updated: February 2, 2026
- Next Review: End of Sprint 2

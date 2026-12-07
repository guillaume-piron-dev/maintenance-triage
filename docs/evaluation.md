# Evaluation with real local models

Specification, section 8: a real model must classify at least **17 of the 20** reference phrases
(category, urgency and unit all correct). Measured on 7 December 2026, on the author's workstation,
with Ollama, temperature 0, one request per phrase.

| Instructions | Model | Total | Category | Urgency | Unit | Language |
| --- | --- | --- | --- | --- | --- | --- |
| v1 | mistral:latest (7B) | **9 / 20** | 20 | 9 | 19 | 19 |
| v2 | mistral:latest (7B) | **14 / 20** | 19 | 15 | 20 | 19 |
| v2 | qwen2.5-coder:7b | **11 / 20** | 19 | 12 | 19 | 15 |
| v2 | qwen2.5-coder:32b | **10 / 20** | 19 | 15 | 16 | 18 |

Latency once the model is loaded: about one second per report for the 7B models, much longer for the 32B model,
which only partly fits on the graphics card.

Four of the ten errors of qwen2.5-coder:32b are the unit written with its word ("mobil-home 7" instead of "7").
The instructions say "the number exactly as written", which allows both readings: the instructions should say
"the identifier only, without the word room, pitch or mobile home". With that reading, the 32B model would score 14 / 20,
like mistral. This clarification is a next step; it has not been measured yet.

## What the first measurement showed

- Categories and units were almost always right. **Urgency was the problem**: the model rated most reports HIGH.
- For "odeur de gaz près de l'emplacement 55", the model answered a category that does not exist (`GAS_LEAK`).
  The parser refused it and the ticket was created as OTHER / NORMAL, marked "to check" (rule R7). The guardrail did its job.

## What changed in v2

Explicit urgency rules, applied in order (HIGH only for safety, active leaks, total power loss or guests locked out;
LOW for minor or cosmetic problems; NORMAL otherwise; the lower level when in doubt), and an explicit ban on invented categories.
The rules are written in general terms. **None of the twenty reference phrases was copied into the instructions**,
so the score is not obtained by showing the model the answers.

## Remaining errors with mistral (v2)

Mostly urgency, and some of them are debatable: a dirty bathroom (expected NORMAL, got LOW), a noisy heater
(expected LOW, got NORMAL). The reference labels were written by one person; a second person should label the set
independently before the threshold is treated as final.

## Conclusion

The threshold of 17 / 20 is **not reached** with the models available on this machine. This is why every proposal
goes through a human decision (rule R8): the model proposes, the manager decides. Next steps:

1. Clarify the unit in the instructions (identifier only), then measure again.
2. Have a second person label the reference phrases, and extend the set to about 100 phrases.
3. Try the company's own model through `ModelClient` (one class to write).
4. Keep the threshold in the specification; do not lower it to make the test pass.

Raw results: `evaluation_*.csv` next to the delivered application.

# Evaluation with real local models

Specification, section 8: a real model must classify at least **17 of the 20** reference phrases
(category, urgency and unit all correct). All runs: the author's workstation, Ollama, temperature 0,
one request per phrase. Raw results: the `evaluation_*.csv` and `reglage_*.csv` files next to the application.

## Final result (specification 0.3, instructions v4) — held-out measurement

The 20 reference phrases were **not used** to write or tune the v4 instructions. This is the first clean measurement.

| Model | Total | Category | Urgency | Unit |
| --- | --- | --- | --- | --- |
| qwen2.5-coder:7b | **13 / 20** | 20 | 13 | 20 |
| mistral:latest (7B) | **10 / 20** | 20 | 10 | 20 |

**The 17 / 20 threshold is not reached.** It has not been lowered.

What the 0.3 changes bought: categories and units are now right on every reference phrase (they were 19 to 20 and 16 to 20
before). What they did not fix: **urgency**. The small local models tick serious facts too easily
("unit unusable" for a broken air conditioner, "guests locked out" for a door that does not lock).

## How we got there

| Date | Instructions | Tuned on | Model | Result |
| --- | --- | --- | --- | --- |
| 07/12 | v1: the model chooses the urgency | — | mistral | 9 / 20 (reference) |
| 07/12 | v2: explicit urgency rules | **written after seeing the v1 errors on the reference phrases** | mistral | 14 / 20 (reference) |
| 07/12 | v2 | same | qwen2.5-coder:7b / 32b | 11 / 20, 10 / 20 (reference) |
| 08/12 | v3: facts, urgency computed in code | tuning set | qwen2.5-coder:7b / mistral | 13 / 30, 11 / 30 (tuning set) |
| 08/12 | v4: categories and facts defined precisely | tuning set | qwen2.5-coder:7b / mistral | 18 / 30, 14 / 30 (tuning set) |
| 08/12 | v4 | — | qwen2.5-coder:7b / mistral | **13 / 20, 10 / 20 (reference, held out)** |

The v2 score of 14 / 20 is **optimistic**: its rules were written after looking at the reference errors.
That is why specification 0.3 separates a tuning set (`development_phrases.csv`, 30 new phrases) from the
held-out reference set, and why a test checks that no reference phrase is copied into the instructions.

## What the measurements taught

1. **Let the model read, let the code decide.** Asked for an urgency, the model over-rates it. Asked for facts, it does
   better on categories and units, but still over-ticks serious facts. Either way, the business rule now lives in code
   (`UrgencyPolicy`), where it is tested and can be changed by the team.
2. **The guardrails work in real conditions.** Models invented categories (`GAS_LEAK`, `WATER_LEAKING`, `HEATING`) and
   units with words in front; the parser refused or cleaned them, and nothing was lost.
3. **7B local models are not enough for urgency.** A human decision on every ticket (rule R8) is not a formality here.

## Next steps

1. Have a second person label both sets independently; some labels are debatable (a dirty bathroom: low or normal?).
2. Measure a larger model, or the company's model, through `ModelClient` (one class to write), with the same held-out set.
3. Keep the threshold. Change the model or the method, not the bar.

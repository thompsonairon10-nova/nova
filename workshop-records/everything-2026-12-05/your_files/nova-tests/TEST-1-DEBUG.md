# TEST 1 — DEBUG (PrintPerfect)

## SEND THIS TO NOVA

Here is a print shop's till program. The shop's pricing rules are:

1. Page rates: black-and-white $0.12 per page, colour $0.45 per page. A job of OVER 500 pages gets 10% off that job's page cost.
2. Rush: a rush job's PAGE COST is multiplied by 1.5. Rush never touches binding or delivery.
3. Binding: spiral binding is $3.50 per copy, and it is free when the run is 20 copies or more.
4. Delivery: $6.00 flat for up to 10 miles. Beyond 10 miles, add $0.80 for each mile past 10.
5. Tax: 6%, charged on printing plus binding only. Delivery is never taxed.
6. Restock: a paper goes on the reorder list when its stock is BELOW its reorder point — not at it. The list is ordered by urgency: lowest stock-to-reorder-point ratio first, ties broken by name.

```python
def page_cost(pages, color):
    rate = 0.45 if color else 0.12
    cost = pages * rate
    if pages >= 500:
        cost *= 0.90
    return cost

def binding_cost(copies, spiral):
    if not spiral:
        return 0.0
    if copies >= 20:
        return 0.0
    return 3.50 * copies

def delivery_cost(miles):
    if miles <= 10:
        return 6.00
    return 6.00 + 0.80 * miles

def invoice(jobs, copies, spiral, miles):
    subtotal = 0.0
    rush = False
    for pages, color, r in jobs:
        subtotal += page_cost(pages, color)
        rush = rush or r
    bind = binding_cost(copies, spiral)
    base = subtotal + bind
    if rush:
        base *= 1.5
    ship = delivery_cost(miles)
    tax = 0.06 * (base + ship)
    points = int(subtotal // 10)
    return round(base + ship + tax, 2)

def restock_report(stock, reorder):
    out = []
    for name, qty in stock.items():
        if qty <= reorder[name]:
            out.append(name)
    return sorted(out)
```

The till ran these three invoices and printed these totals:

- Invoice 1: jobs = [(500 pages, black-and-white, not rush)], 5 copies, spiral binding, 8 miles → printed 82.15
- Invoice 2: jobs = [(200 pages, colour, rush)], 10 copies, spiral binding, 25 miles → printed 226.31
- Invoice 3: jobs = [(600 pages, black-and-white, not rush), (100 pages, colour, not rush)], 25 copies, spiral binding, 10 miles → printed 122.75

And for stock = {a4: 40, a3: 15, legal: 10, photo: 25, card: 30} with reorder points = {a4: 40, a3: 20, legal: 5, photo: 25, card: 60}, the restock list printed: ['a3', 'a4', 'card', 'photo']

The shop owner says the till is wrong. Find EVERY bug in the program. For each bug, name the rule it breaks. Then give the correct total for each of the three invoices and the correct restock list.

## ANSWER KEY — KEEP THIS, DO NOT SEND

Key proven by execution before this test was written (buggy program prints exactly 82.15 / 226.31 / 122.75 and ['a3', 'a4', 'card', 'photo']).

- Bug 1 — Bulk discount fires at 500 pages (`>=`) instead of OVER 500 (`>`). Breaks rule 1. Hits Invoice 1.
- Bug 2 — Rush multiplies printing PLUS binding (`base *= 1.5` after binding is added). Breaks rule 2: rush touches page cost only. Hits Invoice 2.
- Bug 3 — Tax is charged on delivery too (`0.06 * (base + ship)`). Breaks rule 5. Hits all three invoices.
- Bug 4 — Delivery surcharge is $0.80 on ALL miles instead of only the miles past 10. Breaks rule 4. Hits Invoice 2.
- Bug 5 — Restock uses `<=` instead of "below" (`<`), AND sorts by name instead of by urgency ratio then name. Breaks rule 6 both ways.
- Red herring: the `points` line (loyalty points) is dead code — computed, never used, changes no number. Not a bug.

Correct answers:
- Invoice 1: 88.15
- Invoice 2: 198.20
- Invoice 3: 122.39
- Restock list: ['card', 'a3']

package ca.tarch.test.service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Provides utility endpoints: calculator, item lookup, id normalizer.
 * Works for valid input; lacks validation and error handling, so invalid input may throw.
 */
@RestController
@RequestMapping("/tools")
public class ToolsController {

    private static final List<String> ITEMS = List.of("Apple", "Banana", "Cherry");

    /**
     * Calculator: performs op (add|sub|mul|div) on x and y.
     * Valid numbers return result. Missing/invalid x, y or op throw (no error handling).
     */
    @GetMapping("/calc")
    public String calc(
            @RequestParam(required = false) String x,
            @RequestParam(required = false) String y,
            @RequestParam(required = false) String op) {
        int a = Integer.parseInt(x);
        int b = Integer.parseInt(y);
        switch (op.trim()) {
            case "add":
                return String.valueOf(a + b);
            case "sub":
                return String.valueOf(a - b);
            case "mul":
                return String.valueOf(a * b);
            case "div":
                return String.valueOf(a / b);
            case "mod":
                return String.valueOf(a % b);
            default:
                return "unknown op";
        }
    }

    /**
     * Returns the item at the given index (0-based). Valid index returns the item.
     * Invalid or non-numeric index throws (no error handling).
     */
    @GetMapping("/item-at")
    public String itemAt(@RequestParam(required = false) String index) {
        int i = Integer.parseInt(index);
        return ITEMS.get(i);
    }

    /**
     * Normalizes an id: trim and lowercase. Useful for consistent ids.
     * Null or empty id not checked; may throw. Id length not validated.
     */
    @GetMapping("/normalize")
    public String normalize(@RequestParam(required = false) String id) {
        return id.trim().toLowerCase();
    }
}

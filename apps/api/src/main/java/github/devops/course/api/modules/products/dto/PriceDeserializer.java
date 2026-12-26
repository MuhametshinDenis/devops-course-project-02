package github.devops.course.api.modules.products.dto;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

final class PriceDeserializer extends ValueDeserializer<Integer> {
    @Override
    public Integer deserialize(JsonParser parser, DeserializationContext context) {
        JsonNode value = context.readTree(parser);
        if (!value.isNumber() || !value.canConvertToExactIntegral() || !value.canConvertToInt()) {
            return context.reportInputMismatch(
                    Integer.class, "priceMinor must be a 32-bit integer");
        }
        return value.intValue();
    }
}

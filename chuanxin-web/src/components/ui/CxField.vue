<script setup lang="ts">
import { computed, useId } from "vue";
import CxIcon from "./CxIcon.vue";

const props = withDefaults(
  defineProps<{
    label?: string;
    hint?: string;
    error?: string;
    ok?: string;
    icon?: string;
    type?: "text" | "password" | "email" | "number" | "search";
    modelValue?: string | number;
    placeholder?: string;
    textarea?: boolean;
    rows?: number;
    disabled?: boolean;
    maxlength?: number;
    autocomplete?: string;
  }>(),
  { type: "text", modelValue: "", rows: 4, textarea: false, disabled: false },
);

const emit = defineEmits<{
  "update:modelValue": [string];
  blur: [FocusEvent];
  enter: [];
}>();

const id = useId();
const isPwd = computed(() => props.type === "password");

function onInput(e: Event) {
  emit(
    "update:modelValue",
    (e.target as HTMLInputElement | HTMLTextAreaElement).value,
  );
}
function onKeydown(e: KeyboardEvent) {
  if (e.key === "Enter" && !props.textarea) emit("enter");
}
</script>

<template>
  <label class="cx-field" :for="id">
    <span v-if="label" class="cx-field__label">
      <span>{{ label }}</span>
      <span v-if="hint && !error && !ok" class="cx-field__hint">{{
        hint
      }}</span>
    </span>

    <span v-if="textarea" class="cx-input-wrap">
      <textarea
        :id="id"
        class="cx-textarea"
        :class="{ 'cx-input--error': !!error }"
        :value="String(modelValue ?? '')"
        :placeholder="placeholder"
        :rows="rows"
        :disabled="disabled"
        :maxlength="maxlength"
        @input="onInput"
        @blur="$emit('blur', $event)"
      />
    </span>

    <span v-else class="cx-input-wrap">
      <CxIcon v-if="icon" :name="icon" :size="18" />
      <input
        :id="id"
        class="cx-input"
        :class="{ 'cx-input--error': !!error }"
        :type="isPwd ? 'password' : type === 'search' ? 'search' : type"
        :value="String(modelValue ?? '')"
        :placeholder="placeholder"
        :disabled="disabled"
        :maxlength="maxlength"
        :autocomplete="autocomplete"
        @input="onInput"
        @blur="$emit('blur', $event)"
        @keydown="onKeydown"
      />
      <span v-if="$slots.tail" class="cx-input-wrap__tail">
        <slot name="tail" />
      </span>
    </span>

    <span v-if="error" class="cx-field__hint cx-field__hint--error">{{
      error
    }}</span>
    <span v-else-if="ok" class="cx-field__hint cx-field__hint--ok">{{
      ok
    }}</span>
    <span v-else-if="hint && label" class="cx-field__hint">{{ hint }}</span>
  </label>
</template>

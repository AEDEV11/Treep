import { useState } from "react";
import { ChevronDown } from "lucide-react";
import { getPublicCopy } from "../i18n";

export function FAQAccordion() {
  const questions = getPublicCopy().faq.items;
  const [openIndex, setOpenIndex] = useState<number | null>(0);
  return (
    <div className="faq-list">
      {questions.map((item, index) => {
        const isOpen = openIndex === index;
        const panelId = `faq-answer-${index + 1}`;
        return (
          <article className={`faq-item ${isOpen ? "faq-item--open" : ""}`} key={item.question}>
            <h3 className="faq-item__heading">
              <button
                className="faq-item__trigger"
                type="button"
                aria-expanded={isOpen}
                aria-controls={panelId}
                onClick={() => setOpenIndex(isOpen ? null : index)}
              >
                <span>{item.question}</span>
                <ChevronDown aria-hidden="true" />
              </button>
            </h3>
            <div
              className="faq-item__panel"
              id={panelId}
              role="region"
              aria-label={item.question}
              hidden={!isOpen}
            >
              <p>{item.answer}</p>
            </div>
          </article>
        );
      })}
    </div>
  );
}

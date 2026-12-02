# Treep public legal draft review copies

These complete Markdown review copies are generated from the structured public-site source at `apps/public-web/src/content/legalDocuments.ts` with:

```sh
npm --workspace @treep/public-web run export:legal-review
```

The TypeScript module is the website source of truth. Regenerate these files after changing a draft and include the refreshed copies in the same review. Every document is a development draft, not legal advice, an active agreement, an approved privacy notice, or a production consent version. These files do not modify the synthetic development policy settings in Firestore.

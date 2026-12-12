# Security checklist

- Never store plaintext passwords.
- Never ship a Supabase service-role/secret key in the APK.
- Use Supabase Auth and enforce Row Level Security.
- Make chat membership the basis for reading/writing messages.
- Keep uploaded files private and authorize downloads.
- Use expiring, single-use QR login tokens; never encode a permanent session token in a QR code.
- Request Android permissions only when the user invokes the related feature.
- Do not claim end-to-end encryption unless a real, reviewed E2EE protocol is implemented.
- Provide block/report controls and a way to handle abuse before inviting a wider audience.
